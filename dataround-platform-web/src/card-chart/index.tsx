/**
 * @author: yuehan124@gmail.com
 * @since: 2025-09-19
 * 
 **/
import { FC, memo, ReactNode } from "react";

import "./index.less";
import { Card } from "antd";

interface IProps {
  title: string;
  value: string;
}

const C: FC<IProps> = (props) => {
  return (
    <Card hoverable>
      <div>
        <div className="panel-title">{props.title}</div>
        <div className="panel-content">
          <span style={{ fontSize: "45px" }}>{props.value}</span>
          <span style={{ fontSize: "28px" }}>%</span>
        </div>
      </div>
    </Card>
  );
};

const CardChart = memo(C);

export default CardChart;
