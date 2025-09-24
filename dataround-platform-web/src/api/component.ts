/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { http, baseAPI } from '../utils';

export const getAppInfo = (appName: string) => {
  return http.get(baseAPI + '/app/' + appName + '/overview', { params: {} });
}

export const getAppConfig = (appName: string) => {
  return http.get(baseAPI + '/app/' + appName + '/config', { params: {} });
}

export const getAppPodNames = (appName: string) => {
  return http.get(baseAPI + '/app/' + appName + '/podNames', { params: {} });
}

export const getAppLogs = (params: any) => {
  var url = baseAPI + '/app/' + params.appName + '/logs?podName=' + params.podName + '&count=100';;
  if (params.offset >= 0) {
    url = url + '&offset=' + params.offset;
  }
  return http.get(url, {});
}

export const doPodRestart = (params: any) => {
  return http.post(baseAPI + '/app/pod/restart?ns=' + params.ns + '&podName=' + params.podName);
}
