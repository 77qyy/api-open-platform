-- KEYS[1] = rate limit key
-- ARGV[1] = replenishRate (tokens per second)
-- ARGV[2] = burstCapacity
-- ARGV[3] = requestedTokens
-- ARGV[4] = nowMillis
-- return 1 allow, 0 reject

local key = KEYS[1]
local rate = tonumber(ARGV[1])
local capacity = tonumber(ARGV[2])
local requested = tonumber(ARGV[3])
local now = tonumber(ARGV[4])

local values = redis.call('HMGET', key, 'tokens', 'timestamp')
local tokens = tonumber(values[1])
local last = tonumber(values[2])

if tokens == nil then
  tokens = capacity
  last = now
end

local delta = math.max(0, now - last)
local filled = math.min(capacity, tokens + (delta * rate / 1000.0))
local allowed = 0

if filled >= requested then
  filled = filled - requested
  allowed = 1
end

redis.call('HMSET', key, 'tokens', filled, 'timestamp', now)
redis.call('PEXPIRE', key, 60000)
return allowed