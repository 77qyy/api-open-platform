declare namespace API {
  type BaseResponse<T> = {
    code: number;
    data: T;
    message?: string;
  };

  type LoginUserVO = {
    id?: number;
    userAccount?: string;
    userName?: string;
    userAvatar?: string;
    userProfile?: string;
    userRole?: string;
    createTime?: string;
    updateTime?: string;
    token?: string;
  };

  type UserLoginRequest = {
    userAccount: string;
    userPassword: string;
  };

  type UserRegisterRequest = {
    userAccount: string;
    userPassword: string;
    checkPassword: string;
  };

  type UserQuotaVO = {
    userId?: number;
    totalNum?: number;
    leftNum?: number;
  };

  type AppVO = {
    id?: number;
    appDesc?: string;
    accessKey?: string;
    status?: number;
    createTime?: string;
  };

  type AppCreateVO = {
    accessKey?: string;
    secretKey?: string;
  };

  type AppAddRequest = {
    appDesc: string;
  };

  type AppUpdateRequest = {
    id: number;
    appDesc: string;
  };

  type InterfaceInfoVO = {
    id?: number;
    name?: string;
    description?: string;
    url?: string;
    method?: string;
    status?: number;
    requestParams?: string;
    responseParams?: string;
    requestExample?: string;
    responseExample?: string;
    createTime?: string;
    updateTime?: string;
  };

  type InterfaceInfoAddRequest = {
    name: string;
    description?: string;
    url: string;
    method: string;
    requestParams?: string;
    responseParams?: string;
    requestExample?: string;
    responseExample?: string;
  };

  type InterfaceInfoUpdateRequest = InterfaceInfoAddRequest & {
    id: number;
  };

  type InterfaceInvokeRequest = {
    appId: number;
    interfaceId: number;
    params?: Record<string, string | number | boolean>;
  };

  type InterfaceInvokeVO = {
    httpStatus?: number;
    requestUrl?: string;
    method?: string;
    body?: string;
  };

  type InterfaceInvokeStatVO = {
    interfaceUrl?: string;
    method?: string;
    statDate?: string;
    successCount?: number;
    failCount?: number;
  };
}
