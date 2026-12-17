DOCKER_IMAGE ?= nextbubble-blog:latest

.PHONY: build-docker run-docker
build-docker:
	docker build --target scratch-report --output type=local,dest=./target/docker .
	docker build --load --tag $(DOCKER_IMAGE) .

run-docker: build-docker
	docker run --rm --pull=never -p 127.0.0.1:8080:8080 -v nextbubble-blog-data:/data $(DOCKER_IMAGE)
