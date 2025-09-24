/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { CheckCircleOutlined, CloseCircleOutlined, ReloadOutlined } from '@ant-design/icons';
import { Button, Card, Col, DatePicker, Form, message, Popconfirm, Row, Select, Space, Spin } from 'antd';
import dayjs, { Dayjs } from 'dayjs';
import { default as EChartsReact } from 'echarts-for-react';
import {
  FC,
  memo, useEffect,
  useState
} from 'react';
import { doPodRestart, getAppInfo } from '../../api/component';
import { getAppDashboard } from '../../api/dashboard';
import useRequest from '../../hooks/useRequest';
import './index.less';
const { RangePicker } = DatePicker;

interface IProps {
  appName: string;
}

interface DataType {
  key: string;
  ns: string;
  name: string;
  status: string;
  age: string;
  restartCount: number;
}

const options = {
  title: {},
  tooltip: {},
  legend: {
    //data: ['0', '1'] example data, correspond to series.name
    bottom: '0%'
  },
  xAxis: {
    data: [],
    axisLabel: {
      formatter: function (value: any) {
        return value;
      },
    },
  },
  yAxis: {
    type: "value",
  },
  series: [],
};

const O: FC<IProps> = ({ appName }) => {
  const [form] = Form.useForm();
  const [appInfos, setAppInfos] = useState<DataType[]>([]);
  const [cpuOption, setCpuOption] = useState(options);
  const [memOption, setMemOption] = useState(options);
  const [lastTime, setLastTime] = useState<number>(10);
  const [showDatePicker, setShowDatePicker] = useState<boolean>(false);
  const [startDate, setStartDate] = useState<Dayjs>();
  const [endDate, setEndDate] = useState<Dayjs>();
  const [refreshInterval, setRefreshInterval] = useState<number>(5);

  const wrapperFun = (res: any) => {
    const tmps: DataType[] = [];
    Object.keys(res).forEach((i) => {
      const seconds = res[i].age / 1000;
      let ageString = seconds > 86400 ? Math.floor(seconds / 86400) + " days" : seconds > 3600 ? Math.floor(seconds / 3600) + " hours" : seconds > 60 ? Math.floor(seconds / 60) + " minutes" : seconds + " seconds";
      tmps.push({
        key: res[i].name,
        ns: res[i].ns,
        name: res[i].name,
        status: res[i].status,
        restartCount: res[i].restartCount,
        age: ageString,
      });
    });
    setAppInfos(tmps);
    return tmps;
  }

  const reqAppInfo = useRequest(getAppInfo, { wrapperFun });
  const formatOptions = (res: any, yAxis: any) => {
    const series: any = [];
    const xAxis: any = [];
    res.result.map((i: any, index: number) => {
      const datas: Number[] = [];
      if (i.value) {
        datas.push(Number(i.value[1]));
      } else if (i.values) {
        i.values.map((j: any) => {
          if (index === 0) {
            const str = dayjs(j[0] * 1000).format("YYYY-MM-DD HH:mm");
            xAxis.push(str);
          }
          datas.push(Number(j[1]));
        });
      }
      series.push({
        name: i.legend,
        type: "line",
        data: datas,
        symbol: "rect",
        symbolSize: 3,
      });
    });
    const newOptions = JSON.parse(JSON.stringify(options));
    newOptions.series = series;
    newOptions.xAxis.data = xAxis;
    newOptions.yAxis = { ...options.yAxis, ...yAxis };
    return newOptions;
  };

  useEffect(() => {
    reqAppInfo.caller(appName);
  }, [appName]);

  useEffect(() => {
    if (appInfos.length > 0) {
      const pods = appInfos.map((i) => i.name);
      const ns = appInfos[0].ns;
      const isRangeQuery = lastTime == -1 && startDate != null && endDate != null;
      let end = dayjs().unix();
      let start = end - lastTime * 60;
      if (isRangeQuery) {
        start = startDate?.unix();
        end = endDate?.unix();
      }
      if (start > end) {
        return;
      }
      const values = { "app": appName, "ns": ns, "pods": pods, "start": start, "end": end };
      reqDashbord.caller(values);
      // refresh interval
      const timer = setInterval(() => {
        let end = dayjs().unix();
        let start = end - lastTime * 60;
        if (isRangeQuery) {
          start = startDate?.unix();
          end = endDate?.unix();
        }
        if (start > end) {
          return;
        }
        const newValues = { ...values, "start": start, "end": end }
        reqDashbord.caller(newValues);
      }, refreshInterval * 1000);
      // clear interlval timer
      return () => {
        if (timer) {
          clearInterval(timer);
        }
      };
    }
  }, [appInfos, lastTime, refreshInterval, startDate, endDate]);

  const reqDashbord = useRequest(getAppDashboard, {
    wrapperFun: (res: any) => {
      // cpuUsage
      const cpuOption = formatOptions(res.cpuUsage.data, {});
      cpuOption.title.text = "CPU Usage";
      setCpuOption(cpuOption);
      // memoryUsage
      const memoryOption = formatOptions(res.memoryUsage.data, {
        type: "value",
        axisLabel: {
          formatter: function (value: any) {
            return Math.floor(Number.parseInt(value) / 1024 / 1024) + "MB";
          },
        },
      });
      memoryOption.title.text = "Memory Usage";
      setMemOption(memoryOption);
      return res;
    },
  });

  const disabledDate = (current: Dayjs) => {
    if (!startDate) {
      return false;
    }
    // If the current time is less than startTime, do disable
    return current.valueOf() < dayjs(startDate).valueOf();
  };

  // param dates type: [Dayjs | null, Dayjs | null] | null
  const handleDateRangeChange = (dates: any, dateStrings: [string, string]) => {
    if (dates && dates.length > 0) {
      setStartDate(dates[0]);
    }
    if (dates && dates.length > 1) {
      setEndDate(dates[1]);
    }
  };

  const reqPodRestart = useRequest(doPodRestart, {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success("Restart successfully");
      } else {
        message.error("Restart failed");
      }
    },
  });
  const restartPod = (ns: string, podName: string) => {
    reqPodRestart.caller({
      ns: ns,
      podName: podName,
    });
  };


  return (
    <div className="overview" style={{ textAlign: 'left' }}>
      <Spin spinning={reqAppInfo.loading}>      
      {
        reqAppInfo.data && (
          <Card size='small'>
            {
              reqAppInfo.data.map((info: any) => {
                return (
                  <Row gutter={[16, 16]}>
                    <Col span={5} style={{ textAlign: 'right' }}>
                      <Space>{info.name}</Space>
                    </Col>
                    <Col span={2}>{
                      info.status === "True" ? <CheckCircleOutlined className="success" /> : <CloseCircleOutlined className="warning" />
                    }</Col>
                    <Col span={2} style={{ textAlign: 'right' }}>
                      <Space>Restart count</Space>
                    </Col>
                    <Col span={2}>{info.restartCount}</Col>
                    <Col span={2} style={{ textAlign: 'right' }}>
                      <Space>Startup duration</Space>
                    </Col>
                    <Col span={6}>{info.age}</Col>
                    <Col span={2}>
                      <Popconfirm title="Confirm restart?" onConfirm={() => restartPod(info.ns, info.name)}>
                        <Button type="link" size="small" style={{ padding: 0, gap: '4px' }}><ReloadOutlined style={{ fontSize: 13 }} />Restart</Button>
                      </Popconfirm>
                    </Col>
                  </Row>
                )
              }
              )}
          </Card>
        )
      }

      <Card style={{ marginTop: '15px', marginBottom: '5px' }} size='small'>
        <Form
          form={form}
          layout="inline"
          initialValues={{
            lastTime: lastTime,
            refreshInterval: refreshInterval
          }}
        >
          <Form.Item name="lastTime" label="Time range">
            <Select
              placeholder="Please select time range"
              onChange={(value: any) => { setLastTime(value); if (value === -1) setShowDatePicker(true); else setShowDatePicker(false); }}
              options={[
                { label: 'Last 10 minutes', value: 10 },
                { label: 'Last 30 minutes', value: 30 },
                { label: 'Last 1 hour', value: 60 },
                { label: 'Last 1 day', value: 1440 },
                { label: 'Custom selection', value: -1 },
              ]}
            />
          </Form.Item>
          {showDatePicker && (
            <Form.Item name="dateRange" label="">
              <RangePicker showTime onChange={handleDateRangeChange} disabledDate={disabledDate} />
            </Form.Item>
          )}
          <Form.Item name="refreshInterval" label="Refresh frequency(seconds)">
            <Select
              placeholder="Please enter refresh frequency"
              onChange={(value) => setRefreshInterval(value)}
              options={[
                { label: '3', value: 3 },
                { label: '5', value: 5 },
                { label: '10', value: 10 },
                { label: '20', value: 20 },
              ]}
            />
          </Form.Item>
        </Form>
      </Card>

      <Row gutter={16}>
        <Col span={12}>
          <Card hoverable><EChartsReact option={cpuOption} /></Card>
        </Col>
        <Col span={12}>
          <Card hoverable><EChartsReact option={memOption} /></Card>
        </Col>
      </Row>
      </Spin>
    </div>
  );
};

const AppOverview = memo(O);

export default AppOverview;