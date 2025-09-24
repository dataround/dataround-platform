import {
    FC,
    memo,
  } from 'react';
  
 
  
  // eslint-disable-next-line @typescript-eslint/no-empty-interface
  interface IProps {
  }
  
  const H: FC<IProps> = () => {
  
    return (
      <div className="home">
        waiting...
      </div>
    );
  };
  
  const MonitorK8s = memo(H);
  
  export default MonitorK8s;