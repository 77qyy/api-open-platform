import { request } from '@umijs/max';

export async function listOnlineInterfaces() {
  return request<API.BaseResponse<API.InterfaceInfoVO[]>>(
    '/api/interface/list',
    {
      method: 'GET',
    },
  );
}

export async function getOnlineInterfaceDoc(id: number) {
  return request<API.BaseResponse<API.InterfaceInfoVO>>('/api/interface/get', {
    method: 'GET',
    params: { id },
  });
}

export async function listAllInterfaces() {
  return request<API.BaseResponse<API.InterfaceInfoVO[]>>(
    '/api/interface/list/all',
    {
      method: 'GET',
    },
  );
}

export async function getInterfaceForAdmin(id: number) {
  return request<API.BaseResponse<API.InterfaceInfoVO>>(
    '/api/interface/get/admin',
    {
      method: 'GET',
      params: { id },
    },
  );
}

export async function addInterface(body: API.InterfaceInfoAddRequest) {
  return request<API.BaseResponse<number>>('/api/interface/add', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function updateInterface(body: API.InterfaceInfoUpdateRequest) {
  return request<API.BaseResponse<boolean>>('/api/interface/update', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    data: body,
  });
}

export async function onlineInterface(id: number) {
  return request<API.BaseResponse<boolean>>('/api/interface/online', {
    method: 'POST',
    params: { id },
  });
}

export async function offlineInterface(id: number) {
  return request<API.BaseResponse<boolean>>('/api/interface/offline', {
    method: 'POST',
    params: { id },
  });
}

export async function deleteInterface(id: number) {
  return request<API.BaseResponse<boolean>>('/api/interface/delete', {
    method: 'POST',
    params: { id },
  });
}

export async function invokeInterface(body: API.InterfaceInvokeRequest) {
  return request<API.BaseResponse<API.InterfaceInvokeVO>>(
    '/api/interface/invoke',
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      data: body,
    },
  );
}

export async function getInvokeStatSummary(days = 7) {
  return request<API.BaseResponse<API.InterfaceInvokeStatVO[]>>(
    '/api/interface/stat/summary',
    {
      method: 'GET',
      params: { days },
    },
  );
}
