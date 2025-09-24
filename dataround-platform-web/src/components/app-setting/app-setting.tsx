/**
 * @auth: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { Button, Col, Form, Popconfirm, Row, Spin } from 'antd';
import TextArea from 'antd/es/input/TextArea';
import {
  FC,
  memo,
  useEffect,
  useState,
} from 'react';
import { getAppConfig } from '../../api/component';
import useRequest from '../../hooks/useRequest';

interface IProps {
  appName: string;
}


const S: FC<IProps> = ({ appName }) => {
  const [form] = Form.useForm();
  const [showSaveButtons, setShowSaveButtons] = useState<Record<string, boolean>>({});


  const formatData = (res: any) => {
    form.setFieldsValue({ configs: res });
    return res;
  }

  const list = useRequest(getAppConfig, { wrapperFun: formatData });

  useEffect(() => {
    list.caller(appName)
  }, [appName]);

  const onFinish = (values: any) => {
    console.log(form.getFieldsValue());
  };

  const handleTextAreaChange = (id: string) => {
    setShowSaveButtons((prev) => ({
      ...prev,
      [id]: true,
    }));
  };

  const handleSubmit = (id: string) => {
    console.log(id);
    form.submit();
  };

  return (
    <div>
      <Spin spinning={list.loading}>
        {
          list.data && (
            <>
              {
                list.data.map((info: any) => {
                  return (
                    <>
                      <Form
                        form={form}
                        layout="vertical"
                        onFinish={onFinish}
                      >
                        <Row>
                          <Col span={23} style={{ textAlign: 'right', visibility: showSaveButtons[info.id] ? 'visible' : 'hidden' }}>
                            <Popconfirm title="Confirm to save the modification?" onConfirm={() => handleSubmit(info.id)}>
                              <Button type="default" htmlType='button'>Save configuration</Button>
                            </Popconfirm>
                          </Col>
                        </Row>
                        <Row>
                          <Col span={23}>
                            <Form.Item name={info.id} style={{ marginTop: -28 }} label={info.kind + ": " + info.name} key={info.id} initialValue={info.value}>
                              <TextArea autoSize={{ minRows: 2, maxRows: 15 }} style={{ resize: 'vertical' }} onChange={() => handleTextAreaChange(info.id)} />
                            </Form.Item>
                          </Col>
                        </Row>
                      </Form>
                    </>
                  )
                })
              }
            </>
          )
        }
      </Spin>
    </div>
  );
};

const AppConfig = memo(S);

export default AppConfig;
