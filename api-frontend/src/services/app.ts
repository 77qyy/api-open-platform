import { request } from '@umijs/max';

export async function listApps() {
  return request<API.BaseResponse<API.AppVO[]>>('/api/app/list', {
    method: 'GET',
  });
}

export async function addApp(body: API.AppAddRequest) {
  return request<API.BaseResponse<API.AppCreateVO>>('/api/app/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function updateApp(body: API.AppUpdateRequest) {
  return request<API.BaseResponse<number>>('/api/app/update', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function deleteApp(id: number) {
  return request<API.BaseResponse<boolean>>('/api/app/delete', {
    method: 'POST',
    params: { id },
  });
}

export async function onlineApp(id: number) {
  return request<API.BaseResponse<boolean>>('/api/app/online', {
    method: 'POST',
    params: { id },
  });
}

export async function offlineApp(id: number) {
  return request<API.BaseResponse<boolean>>('/api/app/offline', {
    method: 'POST',
    params: { id },
  });
}

export async function resetAppKey(id: number) {
  return request<API.BaseResponse<API.AppCreateVO>>('/api/app/key/reset', {
    method: 'POST',
    params: { id },
  });
}
