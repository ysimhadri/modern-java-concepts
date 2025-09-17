# Deployment Guide

This application is containerized and ready to deploy to various cloud platforms. Below are instructions for deploying to popular open-source and free cloud platforms.

## Prerequisites
- Docker installed locally
- Git repository (GitHub, GitLab, etc.)
- Account on chosen cloud platform

## Building Docker Image Locally

```bash
# Build the Docker image
docker build -t modern-java-concepts:latest .

# Run locally
docker-compose up

# Or run with docker directly
docker run -p 8080:8080 modern-java-concepts:latest
```

## Deployment Options

### 1. Railway (Recommended - Free Tier Available)

Railway offers a generous free tier and easy deployment from GitHub.

**Steps:**
1. Sign up at [railway.app](https://railway.app)
2. Connect your GitHub repository
3. Railway will automatically detect the Dockerfile
4. Deploy with one click

**CLI Deployment:**
```bash
# Install Railway CLI
npm i -g @railway/cli

# Login
railway login

# Initialize project
railway init

# Deploy
railway up
```

### 2. Render (Free Tier Available)

Render provides free hosting for web services with automatic deploys from Git.

**Steps:**
1. Sign up at [render.com](https://render.com)
2. Create a new Web Service
3. Connect your GitHub repository
4. Render will use the `render.yaml` configuration
5. Deploy automatically on push

### 3. Fly.io (Free Tier with Credit)

Fly.io offers global deployment with a free tier.

**Steps:**
```bash
# Install Fly CLI
curl -L https://fly.io/install.sh | sh

# Sign up
fly auth signup

# Launch app (uses fly.toml)
fly launch

# Deploy
fly deploy
```

### 4. Google Cloud Run (Free Tier)

Cloud Run offers a generous free tier and scales to zero.

**Steps:**
```bash
# Configure gcloud
gcloud auth login
gcloud config set project YOUR_PROJECT_ID

# Build and push to Container Registry
gcloud builds submit --tag gcr.io/YOUR_PROJECT_ID/modern-java-concepts

# Deploy to Cloud Run
gcloud run deploy modern-java-concepts \
  --image gcr.io/YOUR_PROJECT_ID/modern-java-concepts \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated
```

### 5. Heroku (Limited Free Tier)

**Steps:**
```bash
# Install Heroku CLI
# Create app
heroku create your-app-name

# Set stack to container
heroku stack:set container

# Deploy
git push heroku main
```

### 6. DigitalOcean App Platform

**Steps:**
1. Sign up at [digitalocean.com](https://digitalocean.com)
2. Create new App
3. Connect GitHub repository
4. Configure using Dockerfile
5. Deploy

## GitHub Actions CI/CD

The project includes a GitHub Actions workflow (`.github/workflows/deploy.yml`) that:
1. Runs tests on every push
2. Builds and pushes Docker image to Docker Hub
3. Deploys to configured platforms

**Required GitHub Secrets:**
```
DOCKER_USERNAME      # Docker Hub username
DOCKER_PASSWORD      # Docker Hub password
RAILWAY_TOKEN        # Railway API token (optional)
RENDER_API_KEY       # Render API key (optional)
RENDER_SERVICE_ID    # Render service ID (optional)
FLY_API_TOKEN        # Fly.io API token (optional)
```

## Environment Variables

Configure these environment variables on your chosen platform:

```env
PORT=8080
SPRING_PROFILES_ACTIVE=production
JAVA_OPTS=-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0
```

## Health Checks

The application exposes health endpoints:
- `/actuator/health` - Basic health check
- `/actuator/info` - Application information

## Monitoring

After deployment, monitor your application:
- Check logs in your cloud platform dashboard
- Monitor memory usage (should stay under 512MB)
- Set up alerts for downtime

## Cost Optimization

To minimize costs:
1. Use platforms that scale to zero (Cloud Run, Fly.io)
2. Set appropriate resource limits in Docker
3. Enable auto-stop for idle instances
4. Use free tiers effectively

## Troubleshooting

Common issues and solutions:

1. **Out of Memory**: Increase container memory limits or adjust JAVA_OPTS
2. **Port Issues**: Ensure PORT environment variable matches exposed port
3. **Build Failures**: Check Java version (requires Java 21)
4. **Virtual Threads**: Ensure --enable-preview flag is included

## Quick Deploy Commands

```bash
# Railway
railway up

# Fly.io
fly deploy

# Render
git push origin main  # Auto-deploys

# Local Docker
docker-compose up -d
```

## SSL/TLS

All recommended platforms provide free SSL certificates automatically.

## Scaling

For production scaling:
1. Increase replica count in deployment configs
2. Set up load balancing
3. Configure auto-scaling policies
4. Use CDN for static assets

## Support

For deployment issues:
- Check platform-specific documentation
- Review application logs
- Verify environment variables
- Ensure Docker image builds successfully locally