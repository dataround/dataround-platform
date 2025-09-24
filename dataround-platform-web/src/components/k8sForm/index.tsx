import { Button, Col, Divider, Form, Input, Row, Select, Space, Spin, message } from "antd";
import { useNavigate } from "react-router-dom";
import { getUnusedHosts, saveOrUpdateK8S } from "../../api/cluster";
import useRequest from "../../hooks/useRequest";
import { FC, memo, useEffect, useState } from "react";
import { MinusCircleOutlined, PlusCircleOutlined } from "@ant-design/icons";

interface IProps {
    k8s: any;
    onClose: () => void;
}

const C: FC<IProps> = ({ k8s, onClose }) => {
    const [form] = Form.useForm();
    const [hostOptions, setHostOptions] = useState<any>([]);
    const [selectedHosts, setSelectedHosts] = useState<string[]>([]); // add state to store the selected host options
    // save or update
    const navigate = useNavigate();

    const reqUnusedHosts = useRequest(getUnusedHosts, {
        wrapperFun: (res: any) => {
            const arr: [] = res.map((item: any) => {
                return {
                    label: item.hostName,
                    value: item.id
                }
            })
            setHostOptions(arr);
            return arr;
        }
    });

    useEffect(() => {
        // const arr: any = [];
        // k8s.hosts.map((host: any) => {arr.push( host.id);});
        // setSelectedHosts(arr);
        reqUnusedHosts.caller();
    }, []);

    const wrapperFun = (res: any) => {
        message.success("Save successfully");
        navigate("/k8s/list");
    }

    const reqSave = useRequest(saveOrUpdateK8S, { wrapperFun });

    const onFinish = (values: any) => {
        const mergedValues = { ...k8s, ...values };
        reqSave.caller(mergedValues);
    };

    const onReset = () => {
        form.resetFields();
    };

    const handleHostChange = (value: string, index: number) => {
        // form.setFieldsValue({
        //     hosts: form.getFieldValue('hosts').map((host: any, i: number) => {
        //         if (i === index) {
        //             return {
        //                 ...host,
        //                 hostName: value,
        //             };
        //         }
        //         return host;
        //     }),
        // });
        console.log( hostOptions.filter((option: any) => !selectedHosts.includes(option.value)))

        const arr: any = [];
        form.getFieldValue('hosts').forEach((obj: { hostName: any; }) => {
            if (obj.hostName) {
             arr.push(obj.hostName);
            }
        });
        console.log([...arr, value]);
        setSelectedHosts([...arr, value]); // update the selected host options
    };

    return (
        <div className="cluster-header">
          <Spin spinning={reqUnusedHosts.loading}>
            {
            hostOptions && hostOptions.length > 0 &&
            <Form
                form={form}
                layout="vertical"
                onFinish={onFinish}
                initialValues={k8s}
            >
                <Divider orientation="left" orientationMargin={0}></Divider>
                <Row gutter={[8, 0]}>
                    <Col span={5}>
                        <Form.Item name="name" label="K8S集群名" rules={[{ required: true, message: '集群名不能为空' }]}>
                            <Input placeholder="cluster1" />
                        </Form.Item>
                    </Col>
                    <Col span={5}>
                        <Form.Item name="containerDataDir" label="容器数据目录" rules={[{ required: true, message: '容器数据目录不能为空' }]}>
                            <Input placeholder="/data/containerd" />
                        </Form.Item>
                    </Col>
                    <Col span={5}>
                        <Form.Item name="svcSubnet" label="K8S服务子网" rules={[{ required: true, message: '服务子网不能为空' }]}>
                            <Input placeholder="10.96.0.0/16" />
                        </Form.Item>
                    </Col>
                    <Col span={5}>
                        <Form.Item name="podSubnet" label="K8S Pod子网" rules={[{ required: true, message: 'Pod子网不能为空' }]}>
                            <Input placeholder="10.244.0.0/12" />
                        </Form.Item>
                    </Col>
                </Row>

                <Row gutter={8}>
                    <Col span={5}>
                        <div><span style={{ color: '#ff5c5e' }}>*</span> 主机名</div>
                    </Col>
                    <Col span={5}>
                        <span><span style={{ color: '#ff5c5e' }}>*</span> K8S角色</span>
                    </Col>
                    <Col span={4}>
                        <span></span>
                    </Col>
                </Row>
                <Form.List name="hosts">
                    {(fields, { add, remove }) => (
                        <>
                            {fields.map(({ key, name, ...restField }, index) => (
                                <Row gutter={8} key={key}>
                                    <Col span={5}>
                                        <Form.Item
                                            {...restField}
                                            name={[name, 'id']}
                                            rules={[{ required: true, message: '主机名不能为空' }]}
                                        >
                                            <Select 
                                                placeholder="select host" 
                                                options={hostOptions.filter((option: any) => !selectedHosts.includes(option.label))} // 过滤掉已选择的选项
                                                onChange={(value, option) => handleHostChange(value, index)} // 添加onChange事件处理函数
                                            />
                                        </Form.Item>
                                    </Col>
                                    <Col span={5}>
                                        <Form.Item
                                            {...restField}
                                            name={[name, 'role']}
                                            rules={[{ required: true, message: 'K8S角色不能为空' }]}
                                        >
                                            <Select placeholder="请选择时间区间"
                                                options={[
                                                    { label: 'master', value: 'M' },
                                                    { label: 'worker', value: 'W' }
                                                ]}>
                                            </Select>
                                        </Form.Item>
                                    </Col>
                                    <Col span={4}>
                                        <Form.Item
                                            {...restField}
                                            name={[name, 'role']}
                                        >
                                            <span>
                                                <PlusCircleOutlined onClick={() => add()} />&nbsp;
                                                <MinusCircleOutlined onClick={() => remove(name)} />
                                            </span>
                                        </Form.Item>
                                    </Col>
                                </Row>
                            ))}
                        </>
                    )}
                </Form.List>
                <Row>
                    <Col span={24} style={{ marginTop: 20, textAlign: 'right' }}>
                        <Button htmlType="button" onClick={onReset} style={{ marginRight: 10 }}>重置</Button>
                        <Button type="primary" htmlType="submit">保存信息</Button>
                    </Col>
                </Row>
            </Form>
        }   
          </Spin>
        </div>
    );
};

const K8sForm = memo(C);

export default K8sForm;