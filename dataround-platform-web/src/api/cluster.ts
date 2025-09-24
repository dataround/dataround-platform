/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 **/
import { http, baseAPI } from '../utils';

// k8s list, include k8s info and host info
export const getK8sInfo = () => {
  return http.get(baseAPI + '/k8s/info');
}

export const saveOrUpdateK8S = (k8s: any) => {
  return http.post(baseAPI + '/k8s/saveOrUpdate', k8s);
}

export const delK8s = (k8sId: string) => {
  return http.delete(baseAPI + '/k8s/delete/' + k8sId);
}

export const getAppPacks = () => {
  return http.get(baseAPI + '/install/appPacks');
}

export const installApps = (params:JSON) => {
  return http.post(baseAPI + '/install/apps',  params);
}

export const installAppsSingle = (appId: string) => {
  return http.post(baseAPI + '/install/app/install/' + appId);
}

export const uninstallAppSingle = (appId: string) => {
  return http.post(baseAPI + '/install/app/uninstall/' + appId);
}

export const installK8s = (k8sId: string) => {
  return http.post(baseAPI + '/install/k8s/' + k8sId, { params: {} });
}

export const getInstallLog = () => {
  return http.get(baseAPI + '/install/logs', { params: {} });
}

// create host
export const saveOrUpdateHost = (host: any) => {
  return http.post(baseAPI + '/k8s/host/saveOrUpdate', host);
}

// delete host
export const delHost = (id: string) => {
  return http.delete(baseAPI + '/k8s/host/' + id);
}

// host list
export const getK8sHosts = (params: any) => {
  let reqParams = params ? "?" + Object.keys(params).map(key => key + "=" + params[key]).join("&") : "";
  return http.get(baseAPI + '/k8s/host/list' + reqParams);
}

// used for monitoring page
export const getK8sHostNames = (params: any) => {
  return http.get(baseAPI + '/k8s/host/listNames');  
}

// used for dropdown list in edit cluster modal dialog
export const getUnusedHosts = (params: any) => {
  return http.get(baseAPI + '/k8s/host/unused');
}