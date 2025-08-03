#!/bin/bash

# Build script for Scala Kubernetes example app
# Builds Docker image using multi-stage build process

set -e

IMAGE_NAME="meetup-k8s-app"
TAG="${1:-latest}"

echo "Building Docker image: ${IMAGE_NAME}:${TAG}"

# Build the Docker image
docker build -t "${IMAGE_NAME}:${TAG}" .

echo "Build completed successfully!"
echo "Image: ${IMAGE_NAME}:${TAG}"

# Show image size
docker images "${IMAGE_NAME}:${TAG}"