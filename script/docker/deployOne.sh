#! /bin/sh
#接收外部参数

project_name=$1


imageName=$harbor_url/$harbor_project_name/$project_name:$tag


#查询容器是否存在，存在则删除
containerId=`docker ps -a | grep -w ${project_name}  | awk '{print $1}'`
if [ "$containerId" !=  "" ] ; then
    #停掉容器
    docker stop $containerId

    #删除容器
    docker rm $containerId

	echo "成功删除容器"
fi

#查询镜像是否存在，存在则删除
imageId=`docker images | grep -w $project_name  | awk '{print $3}'`

if [ "$imageId" !=  "" ] ; then

    #删除镜像
    docker rmi -f $imageId

	echo "成功删除镜像"
fi

# 获取当前目录并存储在变量current_dir中
current_dir=$(pwd)
 
# 打印当前目录
echo "当前目录是: $current_dir"

echo "启动服务 docker-compose up -d $project_name"
# 登录Harbor
cd /home/yudao/docker

docker-compose up -d $project_name

echo "容器启动成功"