/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import dayjs from 'dayjs';
import { http, baseAPI } from '../utils';

// monitor page
export const getDashboard = (params: any) => {
  return http.get(baseAPI + '/monitor/host/' + params.host, { params: { "start": params.start, "end": params.end } });
}

// dashboard page
export const getK8sDashboard = () => {
  const end = dayjs().unix();
  const start = end - 360;
  return http.get(baseAPI + '/monitor/k8s/', { params: { "start": start, "end": end } });
}

// dashboard page
export const getK8sCpumem = () => {
  return http.get(baseAPI + '/monitor/k8s/cpumem');
}

// app-overview page
export const getAppDashboard = (params: any) => {
  // ns: params.ns, pods: params.pods, start: params.max, end: params.min
  return http.post(baseAPI + '/monitor/app/' + params.app, params);
}