import { request } from '@umijs/max';

export async function userLogin(body: API.UserLoginRequest) {
  return request<API.BaseResponse<API.LoginUserVO>>('/api/user/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function userRegister(body: API.UserRegisterRequest) {
  return request<API.BaseResponse<number>>('/api/user/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function getLoginUser() {
  return request<API.BaseResponse<API.LoginUserVO>>('/api/user/get/login', {
    method: 'GET',
  });
}

export async function getUserQuota() {
  return request<API.BaseResponse<API.UserQuotaVO>>('/api/user/quota', {
    method: 'GET',
  });
}
