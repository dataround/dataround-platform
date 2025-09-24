### download docker offline package

```shell
yum install yum-utils  
yum-config-manager --add-repo https://mirrors.aliyun.com/docker-ce/linux/centos/docker-ce.repo
yum install --downloadonly --downloaddir=docker docker-ce
```

yum install --downloadonly --downloaddir=ntpdate ntpdate  