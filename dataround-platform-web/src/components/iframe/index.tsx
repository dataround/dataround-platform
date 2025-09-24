import React, { useEffect, useState } from "react";

interface IFrameProps {
  url: string;
}

const IFrameComponent: React.FC<IFrameProps> = ({ url }) => {
  const [height, setHeight] = useState(675);
  useEffect(() => {
    // let iframe: HTMLIFrameElement | null = null;

    // const resizeIframe = () => {
    //   if (iframe && iframe.contentWindow) {
    //     try {
    //       const contentDoc = iframe.contentWindow.document;
    //       const newHeight = Math.max(
    //         contentDoc.body.scrollHeight,
    //         contentDoc.documentElement.scrollHeight
    //       );
    //       if (newHeight !== height) {
    //         setHeight(newHeight);
    //       }
    //     } catch (error) {
    //       clearInterval(intervalId);
    //     }
    //   }
    // };
    // // time interval
    // const intervalId = setInterval(resizeIframe, 1000);
    // // query iframe
    // iframe = document.querySelector("iframe") as HTMLIFrameElement;
    // // clear interval
    // return () => clearInterval(intervalId);
  }, [height]);

  return (
    <div style={{ width: "100%", height: "100%", overflowY: 'hidden' }}>
      <iframe
        // ref={(ref) => {
        //   if (ref) {
        //     ref.style.height = `${height}px`;
        //   }
        // }}
        src={url}
        frameBorder={0}
        style={{ width: "100%", height: "100%"}}
      ></iframe>
    </div>
  );
};

export default IFrameComponent;
