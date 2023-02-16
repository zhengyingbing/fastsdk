#!/bin/sh

echo "调用脚本:$1"


curl -H private-token:${REPOSITORY_TOKEN} http://111.202.202.146:50012/gitlab/api/v4/projects/236/repository/files/$1/raw?ref=main | sh
