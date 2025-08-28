
../gradlew build -x test &&

docker build -f src/main/docker/Dockerfile.jvm -t docker.dankito.net/dankito/access-log-visualizer-jvm . &&

docker push docker.dankito.net/dankito/access-log-visualizer-jvm