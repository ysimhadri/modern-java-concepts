#!/bin/bash

# Deployment script for Modern Java Concepts application

set -e

echo "🚀 Modern Java Concepts Deployment Script"
echo "========================================="

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${GREEN}✓${NC} $1"
}

print_error() {
    echo -e "${RED}✗${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

# Check if Docker is installed and running
check_docker() {
    if ! command -v docker &> /dev/null; then
        print_error "Docker is not installed. Please install Docker first."
        echo "Visit: https://docs.docker.com/get-docker/"
        exit 1
    fi
    
    if ! docker info &> /dev/null; then
        print_error "Docker daemon is not running. Please start Docker."
        exit 1
    fi
    
    print_status "Docker is installed and running"
}

# Build the application
build_app() {
    echo ""
    echo "Building application with Maven..."
    if mvn clean package -DskipTests; then
        print_status "Application built successfully"
    else
        print_error "Maven build failed"
        exit 1
    fi
}

# Build Docker image
build_docker() {
    echo ""
    echo "Building Docker image..."
    if docker build -t modern-java-concepts:latest .; then
        print_status "Docker image built successfully"
    else
        print_error "Docker build failed"
        exit 1
    fi
}

# Run with Docker Compose
run_compose() {
    echo ""
    echo "Starting application with Docker Compose..."
    if docker-compose up -d; then
        print_status "Application started successfully"
        echo ""
        echo "Application is running at: http://localhost:8080"
        echo "Health check: http://localhost:8080/actuator/health"
    else
        print_error "Docker Compose failed"
        exit 1
    fi
}

# Deploy to Railway
deploy_railway() {
    echo ""
    echo "Deploying to Railway..."
    if command -v railway &> /dev/null; then
        railway up
    else
        print_warning "Railway CLI not installed"
        echo "Install with: npm i -g @railway/cli"
    fi
}

# Deploy to Fly.io
deploy_fly() {
    echo ""
    echo "Deploying to Fly.io..."
    if command -v fly &> /dev/null; then
        fly deploy
    else
        print_warning "Fly CLI not installed"
        echo "Install with: curl -L https://fly.io/install.sh | sh"
    fi
}

# Main menu
show_menu() {
    echo ""
    echo "Select deployment option:"
    echo "1) Build application only"
    echo "2) Build Docker image"
    echo "3) Run locally with Docker Compose"
    echo "4) Deploy to Railway"
    echo "5) Deploy to Fly.io"
    echo "6) Full local deployment (build + docker + run)"
    echo "7) Exit"
    echo ""
    read -p "Enter choice [1-7]: " choice
}

# Main execution
main() {
    show_menu
    
    case $choice in
        1)
            build_app
            ;;
        2)
            check_docker
            build_docker
            ;;
        3)
            check_docker
            run_compose
            ;;
        4)
            check_docker
            build_docker
            deploy_railway
            ;;
        5)
            check_docker
            build_docker
            deploy_fly
            ;;
        6)
            check_docker
            build_app
            build_docker
            run_compose
            ;;
        7)
            echo "Exiting..."
            exit 0
            ;;
        *)
            print_error "Invalid option"
            exit 1
            ;;
    esac
    
    echo ""
    print_status "Deployment complete!"
}

# Run main function
main