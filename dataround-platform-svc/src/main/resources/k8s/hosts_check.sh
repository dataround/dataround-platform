#!/usr/bin/env bash

script_path=`dirname "$0"`
script_path=`cd "$script_path"; pwd`

#e.g. 192.168.1.10    host1.tst.com
host_item="$@"

# check /etc/hosts exists host_item
if ! grep -q "$host_item" /etc/hosts; then
    echo "$host_item" >> /etc/hosts
    echo "$host_item added to /etc/hosts"
else
    echo "$host_item already exists in /etc/hosts"
fi