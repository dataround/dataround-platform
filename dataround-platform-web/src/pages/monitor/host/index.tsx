import { Card, Col, DatePicker, Form, Row, Select, Spin } from "antd";
import dayjs, { Dayjs } from "dayjs";
import { FC, memo, useEffect, useState } from "react";
import { useTranslation } from 'react-i18next';
import { getK8sHostNames } from "../../../api/cluster";
import { getDashboard } from "../../../api/dashboard";
import useRequest from "../../../hooks/useRequest";
import "./index.less";
import EChartsReact from "echarts-for-react";
import { last } from "rxjs";
const { RangePicker } = DatePicker;

const options = {
  title: {
    text: ''
  },
  tooltip: {},
  legend: {
    //data: ['0', '1'] // 图例数据，与series中的name对应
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

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IProps { }

const H: FC<IProps> = () => {
  const { t } = useTranslation();
  const [form] = Form.useForm();
  const [selectedValue, setSelectedValue] = useState<string>();
  // echarts options
  const [cpuOption, setCpuOption] = useState(options);
  const [loadOption, setLoadOption] = useState(options);
  const [memOption, setMemOption] = useState(options);
  const [diskUsageOption, setDiskUsageOption] = useState(options);
  const [diskIOOption, setDiskIOOption] = useState(options);
  const [networkIOption, setNetworkIOOption] = useState(options);
  const [lastTime, setLastTime] = useState<number>(10);
  const [showDatePicker, setShowDatePicker] = useState<boolean>(false);
  const [startDate, setStartDate] = useState<Dayjs>();
  const [endDate, setEndDate] = useState<Dayjs>();
  const [refreshInterval, setRefreshInterval] = useState<number>(10);

  const onchange = (key: string) => {
    setSelectedValue(key);
  };

  const list = useRequest(getK8sHostNames, {
    wrapperFun: (res: any) => {
      const arr: object[] = [];
      Object.keys(res).forEach((i) => {
        arr.push({ value: res[i].hostName, label: res[i].hostName });
      });
      return arr;
    },
  });
  useEffect(() => {
    list.caller();
  }, []);

  useEffect(() => {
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
    const values = { "host": selectedValue, "start": start, "end": end };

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
  }, [selectedValue, lastTime, refreshInterval, startDate, endDate]);

  useEffect(() => {
    if (list.data && list.data.length > 0) {
      // 当数据加载完成并且存在至少一个选项时，设置 selectedValue 为第一个选项的 value
      console.log(list.data[0]);
      // TODO: why
      setSelectedValue(list.data[0]);
      console.log("selectedValue::", selectedValue);
      // 触发 onChange 事件以获取初始数据
      onchange(list.data[0].value);
    }
  }, [list.data]);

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

  // request k8s namespaces
  const reqDashbord = useRequest(getDashboard, {
    wrapperFun: (res: any) => {
      // cpu
      const cpuOption = formatOptions(res.cpuUsage.data, {
        min: 0,
        max: 100,
        interval: 25,
        axisLabel: {
          formatter: function (value: string) {
            return value + "%";
          },
        },
      });
      cpuOption.title.text = t('monitor.host.cpuUsage');
      setCpuOption(cpuOption);
      // load
      const loadOption = formatOptions(res.load.data, {});
      loadOption.title.text = t('monitor.host.loadAverage');
      setLoadOption(loadOption);
      // memeory
      const memOption = formatOptions(res.memoryUsage.data, {});
      memOption.title.text = t('monitor.host.memoryUsage');
      setMemOption(memOption);
      // disk io
      const diskIOOption = formatOptions(res.diskIO.data, {});
      diskIOOption.title.text = t('monitor.host.diskIO');
      setDiskIOOption(diskIOOption);
      // network read
      const networkIOOption = formatOptions(res.networkIO.data, {});
      networkIOption.title.text = t('monitor.host.networkIO');
      setNetworkIOOption(networkIOption);
      // disk usage
      const diskUsageOption = formatOptions(res.diskUsage.data, {});
      diskUsageOption.title.text = t('monitor.host.diskUsage');
      setDiskUsageOption(diskUsageOption);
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

  return (
    <div className="module">
      <Spin spinning={list.loading}>
      <div className="dashboard">
        <div className="component-header">
          <Form form={form} layout="inline"
            initialValues={{
              host: selectedValue,
              lastTime: lastTime,
              refreshInterval: refreshInterval
            }}
          >
            <Form.Item name="host" label={t('monitor.host.clusterHost')}>
              <Select
                placeholder={t('monitor.host.selectHost')}
                onChange={onchange}
                options={list.data}
                value={selectedValue}
              />
            </Form.Item>
            <Form.Item name="lastTime" label={t('monitor.host.timeRange')}>
              <Select
                placeholder={t('monitor.host.selectTimeRange')}
                onChange={(value: any) => { setLastTime(value); if (value === -1) setShowDatePicker(true); else setShowDatePicker(false); }}
                options={[
                  { label: t('monitor.host.last10Minutes'), value: 10 },
                  { label: t('monitor.host.last30Minutes'), value: 30 },
                  { label: t('monitor.host.last1Hour'), value: 60 },
                  { label: t('monitor.host.last1Day'), value: 1440 },
                  { label: t('monitor.host.customSelection'), value: -1 },
                ]}
              />
            </Form.Item>
            {showDatePicker && (
              <Form.Item name="dateRange" label="">
                <RangePicker 
                  showTime 
                  onChange={handleDateRangeChange} 
                  disabledDate={disabledDate} 
                  placeholder={[t('common.startDate'), t('common.endDate')]}
                />
              </Form.Item>
            )}
            <Form.Item name="refreshInterval" label={t('monitor.host.refreshFrequency')}>
              <Select
                placeholder={t('monitor.host.enterRefreshFrequency')}
                onChange={(value) => setRefreshInterval(value)}
                options={[
                  { label: t('monitor.host.seconds', { count: 3 }), value: 3 },
                  { label: t('monitor.host.seconds', { count: 5 }), value: 5 },
                  { label: t('monitor.host.seconds', { count: 10 }), value: 10 },
                  { label: t('monitor.host.seconds', { count: 20 }), value: 20 },
                ]}
              />
            </Form.Item>
          </Form>
        </div>
      </div>
      <div>
        <Row gutter={16} className="dashboard_row">
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={cpuOption} />
            </Card>
          </Col>
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={loadOption} />
            </Card>
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={memOption} />
            </Card>
          </Col>
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={diskUsageOption} />
            </Card>
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={diskIOOption} />
            </Card>
          </Col>
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={networkIOption} />
            </Card>
          </Col>
        </Row>
      </div>
      </Spin>
    </div>
  );
};

const MonitorHost = memo(H);

export default MonitorHost;
