/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { FC, memo, useEffect, useState } from "react";
import useRequest from "../../hooks/useRequest";
import { getAppLogs } from "../../api/component";
// Using ES6 import syntax
import hljs from "highlight.js/lib/core";
import java from "highlight.js/lib/languages/java";
import "highlight.js/styles/default.css";
// Then register the languages you need
hljs.registerLanguage("java", java);
import "./index.less";
import { Spin } from "antd";
import { DownOutlined } from "@ant-design/icons";

interface IProps {
  appName: string;
  podName: string;
}

const S: FC<IProps> = (params) => {
  const [logMsg, setLogMsg] = useState<string[]>([]);
  const [offset, setOffset] = useState<number>(-1);

  const formatLogs = (res: any) => {
    logMsg.unshift(res.logs);
    setOffset(res.offset);
    // if need to update state to reflect the latest log array
    //setLogMsg([...logMsg]);
  };

  const requestLogs = useRequest(getAppLogs, { wrapperFun: formatLogs });

  useEffect(() => {
    loadMoreLogs();
  }, []);

  const loadMoreLogs = () => {
    requestLogs.caller({
      appName: params.appName,
      podName: params.podName,
      offset: offset - 100,
      limit: 100,
    });
  };

  const highlightLogs = (logs: string) => {
    const highlightedCode = hljs.highlight(logs, { language: "java" }).value;
    return highlightedCode;
  };

  return (
    <div className="logview">
      <div style={{textAlign: "center", width:"75%"}}>
        {offset > 0 ? (<a onClick={loadMoreLogs}> +++ show older logs</a>) : ""}
      </div>
      <Spin spinning={requestLogs.loading}>
      {logMsg.map((item, index) => (
        <div key={index}>
          <pre>
            <code
              className="language-java code"
              dangerouslySetInnerHTML={{ __html: highlightLogs(item) }}
            />
          </pre>
        </div>
      ))}
      </Spin>
    </div>
  );
};

const LogViewer = memo(S);

export default LogViewer;
