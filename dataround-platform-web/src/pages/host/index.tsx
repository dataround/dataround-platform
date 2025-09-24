/**
 * @auth: yuehan124@gmail.com
 * @time: 2023/5/27
 * @func:
 * @params:
 * @return:
 * @updateTime:
 **/
import { CheckCircleOutlined, CheckCircleTwoTone, CloseCircleOutlined, DeleteOutlined, EditOutlined } from '@ant-design/icons';
import { Button, Col, Form, Input, message, Popconfirm, Row, Space, Spin, Table, TableProps, Tabs } from 'antd';
import Modal from 'antd/es/modal/Modal';
import {
  FC,
  memo,
  useEffect,
  useState,
} from 'react';
import { useTranslation } from 'react-i18next';
import { delHost, getK8sHosts, saveOrUpdateHost } from '../../api/cluster';
import useRequest from '../../hooks/useRequest';

interface DataType {
  key: string;
  hostName: string;
  ip: string;
  sshUser: string;
  sshPwd: string;
  sshPort: string;
  createTime: string;
  status: number;
}

// eslint-disable-next-line @typescript-eslint/no-empty-interface
interface IProps {
}

const C: FC<IProps> = () => {
  const { t } = useTranslation();
  const [form] = Form.useForm();
  const [refresh, setRefresh] = useState<number>(0);
  const [tableData, setTableData] = useState<DataType[]>([]);
  const [totalCount, setTotalCount] = useState<number>(0);
  const [pageSize, setPageSize] = useState<number>(10);
  const [showModal, setShowModal] = useState(false);
  const [modalTitle, setModalTitle] = useState<string>(t('host.addHost'));

  const columns: TableProps<DataType>["columns"] = [
    {
      key: 'hostName',
      title: t('host.hostName'),
      dataIndex: 'hostName',
    },
    {
      key: 'ip',
      title: 'IP',
      dataIndex: 'ip',
    },
    {
      key: 'sshUser',
      title: t('host.loginAccount'),
      dataIndex: 'sshUser',
    },
    {
      key: 'sshPwd',
      title: t('host.loginPassword'),
      dataIndex: 'sshPwd',
    },
    {
      key: 'sshPort',
      title: t('host.sshPort'),
      dataIndex: 'sshPort',
    },
    {
      title: t('host.createTime'),
      key: "createTime",
      dataIndex: "createTime",
    },
    {
      key: 'status',
      title: t('host.status'),
      render: (_, record) => {
        return (
          record.status === 1 ? <CheckCircleOutlined className="success" /> : <CloseCircleOutlined className="warning" />
        );
      }
    },
    {
      title: t('host.operations'),
      key: "action",
      render: (_, record) => (
        <Space size="small">
          <Button type="link" style={{ padding: 0, gap: '4px' }} onClick={() => handleEdit(record)}><EditOutlined />{t('host.edit')}</Button>
          <Popconfirm title={t('host.confirmDelete')} onConfirm={() => handleDelete(record)}>
            <Button type="link" style={{ padding: 0, gap: '4px' }}><DeleteOutlined />{t('host.delete')}</Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  const initialValues = {
    id: '',
    hostName: '',
    ip: '',
    sshUser: '',
    sshPwd: '',
    sshPort: "22",
  };

  const formatData = (res: any) => {
    setPageSize(res.size);
    setTotalCount(res.total);
    const records = res.records;
    const arr: DataType[] = [];
    Object.keys(records).forEach((i) => {
      arr.push({
        key: records[i].id,
        hostName: records[i].hostName,
        ip: records[i].ip,
        sshUser: records[i].sshUser,
        sshPwd: records[i].sshPwd,
        sshPort: records[i].sshPort,
        createTime: records[i].createTime,
        status: records[i].status
      });
    });
    setTableData(arr);
    return arr;
  }

  const reqHosts = useRequest(getK8sHosts, { wrapperFun: formatData });

  useEffect(() => {
    reqHosts.caller({ size: pageSize })
  }, [refresh]);

  const handleEdit = (record: DataType) => {
    setModalTitle(t('host.editHost'));
    initialValues.id = record.key;
    initialValues.hostName = record.hostName;
    initialValues.ip = record.ip;
    initialValues.sshUser = record.sshUser;
    initialValues.sshPwd = record.sshPwd;
    initialValues.sshPort = record.sshPort;
    form.setFieldsValue(initialValues);
    setShowModal(true);
  }

  const reqSave = useRequest(saveOrUpdateHost, {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success(t('host.saveSuccess'));
        setShowModal(false);
        setRefresh(Math.random);
      } else {
        // res.msg include form validation message
        message.error(t('host.saveFailed') + "\n" + res.msg);
      }
      return res;
    }
  });

  const handleDelete = (record: any) => {
    reqDelete.caller(record.key);
  }

  const reqDelete = useRequest(delHost, {
    wrapperFun: (res: any) => {
      if (res == true) {
        message.success(t('host.deleteSuccess'));
        setRefresh(Math.random);
      } else {
        message.error(t('host.deleteFailed'));
      }
      return res;
    }
  });

  const onPageChange = (current: number, size: number) => {
    setPageSize(size);
    reqHosts.caller({ current: current, size: size });
  };

  const onFinish = (e: any) => {
    form.validateFields().then((values) => {
      reqSave.caller(values);
    })
  };

  return (
    <div className='host module'>
      <Spin spinning={reqHosts.loading}>      
      <Tabs defaultActiveKey="tabList" items={[{
        key: "tabList",
        label: t('host.hostList')
      }]}
      />

      <Row>
        <Col span={24} style={{ textAlign: 'right' }}>
          <Button type="primary" htmlType="submit" onClick={() => { setShowModal(true) }} >{t('host.addHost')}</Button>
        </Col>
      </Row>
      <Table columns={columns} dataSource={tableData} rowKey="id" pagination={{ pageSize: pageSize, total: totalCount, onChange: onPageChange }} size='small' />

      <Modal title={modalTitle} open={showModal} onOk={onFinish} onCancel={(e) => { setShowModal(false) }} closable={false}>
        <Form form={form} onFinish={onFinish} labelAlign='right' labelCol={{ span: 4 }} wrapperCol={{ span: 18 }} initialValues={initialValues} style={{ marginTop: 25 }}>
          <Form.Item label="id" name="id" style={{ display: 'none' }}>
            <Input />
          </Form.Item>
          <Form.Item label={t('host.hostName')} name="hostName" rules={[{ required: true, message: t('host.enterHostName') }]}>
            <Input placeholder={t('host.enterHostName')} />
          </Form.Item>
          <Form.Item label="IP" name="ip" rules={[{ required: true, message: t('host.enterHostIP') }]}>
            <Input placeholder={t('host.enterHostIP')} />
          </Form.Item>
          <Form.Item label={t('host.loginAccount')} name="sshUser" rules={[{ required: true, message: t('host.enterLoginAccount') }]}>
            <Input placeholder={t('host.enterLoginAccount')} />
          </Form.Item>
          <Form.Item label={t('host.loginPassword')} name="sshPwd" rules={[{ required: true, message: t('host.enterLoginPassword') }]}>
            <Input placeholder={t('host.enterLoginPassword')} />
          </Form.Item>
          <Form.Item label={t('host.sshPort')} name="sshPort" rules={[{ required: true, message: t('host.enterSSHPort') }]}>
            <Input placeholder={t('host.enterSSHPort')} />
          </Form.Item>
        </Form>
      </Modal>
      </Spin>
    </div>
  );
};

const HostList = memo(C);

export default HostList;
