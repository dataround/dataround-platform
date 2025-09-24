# local pv define for s3g, om, scm, datanode
<#list hosts as host>
apiVersion: v1
kind: PersistentVolume
metadata:
  name: hdfs-datanode-${host.shortName} # pv name
spec:
  capacity:
    storage: 10240Gi
  volumeMode: Filesystem
  accessModes:
    - ReadWriteOnce
  persistentVolumeReclaimPolicy: Retain
  storageClassName: hdfs-storage
  local:
    path: /data/hadoop/datanode # make sure exists
  nodeAffinity:
    required:
      nodeSelectorTerms:
        - matchExpressions:
            - key: kubernetes.io/hostname
              operator: In
              values:
                - ${host.hostName} #

<#if host_has_next>
---
</#if>
</#list>
