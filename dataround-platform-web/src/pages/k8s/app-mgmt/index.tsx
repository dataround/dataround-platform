/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { Button, Card, Col, Form, InputRef, Row, Spin, Table, Tooltip, message } from 'antd';
import {
  FC,
  memo,
  useEffect,
  useRef,
  useState,
} from 'react';

import { DeleteOutlined, DownloadOutlined } from '@ant-design/icons';
import { getAppPacks, installApps, installAppsSingle, uninstallAppSingle } from '../../../api/cluster';
import useRequest from '../../../hooks/useRequest';
import './index.less';

interface IProps { }

const C: FC<IProps> = () => {
  const [form] = Form.useForm();
  const [refresh, setRefresh] = useState<number>(0);

  const columns = [
    {
      title: '应用名称',
      dataIndex: 'name',
    },
    {
      title: '描述',
      dataIndex: 'desc',
      width: '65%',
      ellipsis: {
        showTitle: true,
      },
      render: (text: string) => (
        <Tooltip placement="topLeft" title={text}>
          <div style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
            {text}
          </div>
        </Tooltip>
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      render: (_: any, record: any) => {
        return (
          record.installed ? "已安装" : "未安装"
        );
      }
    },
    {
      title: '操作',
      render: (_: any, record: any) => {
        return record.installed ? 
          <a onClick={() => handleUninstall(record.id)}><DeleteOutlined /> 卸载</a> : 
          <a onClick={() => handleInstall(record.id)}><DownloadOutlined /> 安装</a>;
      }
    },
  ];

  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  // rowSelection object indicates the need for row selection
  const rowSelection = {
    selectedRowKeys,
    onChange: (newSelectedRowKeys: React.Key[]) => {
      setSelectedRowKeys(newSelectedRowKeys);
    }
  };
  const reqPacks = useRequest(getAppPacks, {
    wrapperFun: (res: any) => {
      return res;
    }
  });

  useEffect(() => {
    reqPacks.caller();
  }, [refresh]);

  // do install
  const reqInstall = useRequest(installApps, {
    wrapperFun: (res: any) => {
      return res;
    }
  });

  const reqInstallSingle = useRequest(installAppsSingle, {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success("应用安装成功");      
        setRefresh(Math.random);
      } else {
        // res.msg include form validation message
        message.error("应用安装失败\n" + res.msg);
      }
      return res;
    }
  });

  // do uninstall
  const reqUninstallSingle = useRequest(uninstallAppSingle  , {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success("应用卸载成功");      
        setRefresh(Math.random);
      } else {
        message.error("应用卸载失败\n" + res.msg);
      }
      return res;
    }
  });

  const handleInstall = (appId: string) => {
    reqInstallSingle.caller(appId);
  };

  const handleUninstall = (appId: string) => {
    reqUninstallSingle.caller(appId);
  };

  const installApp = (values: any) => {
    const params = { "apps": selectedRowKeys }
    reqInstall.caller(params);
  };

  return (
    <>
      <div className="component">
        <Row>
          <Col span={24} style={{ marginTop: 0, marginBottom: 0, textAlign: 'right' }}>
            <Button type="default" htmlType='button' onClick={installApp}>批量安装</Button>
          </Col>
        </Row>
        <div className="component-list">
          <Spin spinning={reqPacks.loading}>
            {
              reqPacks.data && (
                <>
                  <Card bodyStyle={{ padding: '0' }} style={{ marginTop: -10 }}>
                    <Table 
                      rowSelection={rowSelection} 
                      columns={columns} 
                      dataSource={reqPacks.data} 
                      rowKey="name" 
                      pagination={false} 
                      size="small" 
                    />
                  </Card>
                </>
              )
            }
          </Spin>
        </div>
      </div>
    </>
  );
};

const ComponentManage = memo(C);

export default ComponentManage;
