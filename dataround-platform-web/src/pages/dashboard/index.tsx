/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { Card, Col, Form, Row, Tabs } from 'antd';
import {
  FC,
  memo,
  useEffect,
  useState,
} from 'react';
import { useTranslation } from 'react-i18next';
import { getK8sCpumem, getK8sDashboard } from '../../api/dashboard';
import useRequest from '../../hooks/useRequest';

import Meta from 'antd/es/card/Meta';
import TabPane from 'antd/es/tabs/TabPane';
import dayjs from "dayjs";
import EChartsReact from 'echarts-for-react';
import "echarts/i18n/langFR";
import CardChart from '../../card-chart';
import "./index.less";
import cmakImage from '/src/assets/images/cmak.png';
import grafanaImage from '/src/assets/images/grafana.png';
import hdfsImage from '/src/assets/images/hdfs.png';
import opensearchImage from '/src/assets/images/opensearch.png';
import prometheusImage from '/src/assets/images/prometheus.png';
import sparkImage from '/src/assets/images/spark.png';

const options = {
  title: {},
  tooltip: {},
  legend: {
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
interface IProps {}
const D: FC<IProps> = () => {
  const { t } = useTranslation();
  const [form] = Form.useForm();
  const { Item } = Form;
  const [cpuUsage, setCpuUsage] = useState("");
  const [memoryUsage, setMemoryUsage] = useState("");
  const [cpuRequest, setCpuRequest] = useState("");
  const [memoryRequest, setMemoryRequest] = useState("");
  // dashboard
  const [cpuOption, setCpuOption] = useState(options);
  const [memoryOption, setMemoryOption] = useState(options);
  const [ioReceivedOption, setIoReceivedOption] = useState(options);
  const [ioSentOption, setIoSentOption] = useState(options);
  const [diskReadOption, setDiskReadOption] = useState(options);
  const [diskWriteOption, setDiskWriteOption] = useState(options);
  const [activeKey, setActiveKey] = useState('dashboard');
  const [refreshInterval, setRefreshInterval] = useState<number>(20);

  const onChange = (key: string) => {
    setActiveKey(key);
  };

  useEffect(() => {
    reqDashbord.caller();
    reqCpumem.caller();
    // refresh interval
    const timer = setInterval(() => {
      reqDashbord.caller();
      reqCpumem.caller();
    }, refreshInterval * 1000);
    // clear interlval timer
    return () => {
      if (timer) {
        clearInterval(timer);
      }
    };
  }, []);

  const reqCpumem = useRequest(getK8sCpumem, {
    wrapperFun: (res: any) => {
      setCpuUsage(res.cpuUsage)
      setCpuRequest(res.cpuRequest);
      setMemoryUsage(res.memUsage);
      setMemoryRequest(res.memRequest);
    },
  });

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

  const reqDashbord = useRequest(getK8sDashboard, {
    wrapperFun: (res: any) => {
      // cpuUsage
      const cpuOption = formatOptions(res.cpuUsage.data, {});
      cpuOption.title.text = t('dashboard.cpuUsage');
      setCpuOption(cpuOption);
      // memoryUsage
      const memoryOption = formatOptions(res.memoryUsage.data, {});
      memoryOption.title.text = t('dashboard.memoryUsage');
      setMemoryOption(memoryOption);
      // ioReceived
      const ioReceivedOption = formatOptions(res.ioReceived.data, {});
      ioReceivedOption.title.text = t('dashboard.networkReceived');
      setIoReceivedOption(ioReceivedOption);
      // ioSent
      const ioSentOption = formatOptions(res.ioSent.data, {});
      ioSentOption.title.text = t('dashboard.networkSent');
      setIoSentOption(ioSentOption);
      // diskRead
      const diskReadOption = formatOptions(res.diskRead.data, {});
      diskReadOption.title.text = t('dashboard.diskRead');
      setDiskReadOption(diskReadOption);
      // diskWrite
      const diskWriteOption = formatOptions(res.diskWrite.data, {});
      diskWriteOption.title.text = t('dashboard.diskWrite');
      setDiskWriteOption(diskWriteOption);
      return res;
    },
  });
  
  return (
    <>  
    <div className='module quickView'>
    <Tabs>  
      <TabPane tab={t('dashboard.quickAccess')} key="quickView">
        <Row gutter={16}>
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="Hadoop HDFS" src={hdfsImage} className="imgLogo" />}
              onClick={() => {window.open('https://hdfs.mydp.io/', '_blank')}}
            >
              <Meta title="Hadoop HDFS" description="" />
            </Card>
          </Col>
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="Spark ThriftServer" src={sparkImage} />}
              onClick={() => {window.open('https://spark.mydp.io/jobs/', '_blank')}}
            >
              <Meta title="Spark ThriftServer" description="" />
            </Card>
          </Col>
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="Grafana" src={grafanaImage} />}
              onClick={() => {window.open('https://grafana.mydp.io', '_blank')}}
            >
              <Meta title="Grafana" description="" />
            </Card>
          </Col>      
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="Prometheus" src={prometheusImage} />}
              onClick={() => {window.open('https://prometheus.mydp.io', '_blank')}}
            >
              <Meta title="Prometheus" description="" />
            </Card>
          </Col>
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="Kafka CMAK" src={cmakImage} />}
              onClick={() => {window.open('https://kafka-cmak.mydp.io', '_blank')}}
            >
              <Meta title="Kafka CMAK" description="" />
            </Card>
          </Col>      
          <Col span={4}>
            <Card
              hoverable
              cover={<img alt="OpenSearch dashboard" src={opensearchImage} />}
              onClick={() => {window.open('https://opensearch.mydp.io', '_blank')}}
            >
              <Meta title="OpenSearch" description="" />
            </Card>
          </Col>      
        </Row>
      </TabPane>
    </Tabs>
    </div>


    <div className='dashboard module'>    
    <Tabs activeKey={activeKey} onChange={onChange}>
      <TabPane tab={t('dashboard.dashboard')} key="dashboard">
        <Row gutter={16} className="dashboard_row">
          <Col span={6}>            
            <CardChart title={t('dashboard.cpuUsageRate')} value={cpuUsage} />
          </Col>
          <Col span={6}>
            <CardChart title={t('dashboard.cpuRequestCommitment')} value={cpuRequest} />
          </Col>
          <Col span={6}>
            <CardChart title={t('dashboard.memoryUtilization')} value={memoryUsage} />
          </Col>
          <Col span={6}>
            <CardChart title={t('dashboard.memoryRequestCommitment')} value={memoryRequest} />
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={24}>
            <Card hoverable><EChartsReact option={cpuOption} /></Card>
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={24}>
            <Card hoverable><EChartsReact option={memoryOption} /></Card>
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={ioReceivedOption} />
            </Card>
          </Col>
          <Col span={12}>
            <Card hoverable><EChartsReact option={ioSentOption} /></Card>
          </Col>
        </Row>
        <Row gutter={16} className="dashboard_row">
          <Col span={12}>
            <Card hoverable>
              <EChartsReact option={diskReadOption} />
            </Card>
          </Col>
          <Col span={12}>
            <Card hoverable><EChartsReact option={diskWriteOption} /></Card>
          </Col>
        </Row>
      </TabPane>

      
    </Tabs>
    </div>

    </>
  );
};

const Dashboard = memo(D);

export default Dashboard;
