/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import {
  FC,
  memo,
  useEffect,
  useState,
} from 'react';
import { Form, Divider, Spin } from 'antd';
import '../index.less';
import TextArea from 'antd/es/input/TextArea';
import useRequest from '../../../hooks/useRequest';
import { getInstallLog, installK8s } from '../../../api/cluster';
import { useParams, useSearchParams } from 'react-router-dom';
 
const formatData = (res: any) => {
  return res;
}

interface IProps {
  doInstall: boolean;
}

const C: FC<IProps> = ({ doInstall }) => {
  //<TextArea value={value} onChange={handleChange} />  
  const [value, setValue] = useState('ddd'); // 初始化value状态   
  const [refreshInterval, setRefreshInterval] = useState(2);
  const handleChange = (event: any) => {
    setValue(event.target.value); // 更新value状态  
  };

  const [form] = Form.useForm();
  const { k8sId } = useParams();
  const reqInstall = useRequest(installK8s, { wrapperFun: formatData });
  const reqLogs = useRequest(getInstallLog, { wrapperFun: formatData });

  useEffect(() => {
    if (doInstall) {
      reqInstall.caller(k8sId);
      // refresh interval
      const timer = setInterval(() => {
        reqLogs.caller(k8sId);
      }, refreshInterval * 1000);
      // clear interlval timer
      return () => {
        if (timer) {
          clearInterval(timer);
        }
      };
    } else {
      reqLogs.caller(k8sId);
    }    
  }, []);

  return (
    <div className='cluster'>
      <Spin spinning={reqLogs.loading}>
        {
          reqLogs.data && (
            <>
              <div className="component-header1">
                <Form
                  form={form}
                >
                  <TextArea style={{ marginTop: 10, height: 500 }} value={reqLogs.data}></TextArea>
                </Form>
              </div>
            </>
          )
        }
      </Spin>
    </div>
  );
};

const InstallLogs = memo(C);

export default InstallLogs;
