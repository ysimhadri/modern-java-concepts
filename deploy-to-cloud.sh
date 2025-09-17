#!/bin/bash

# Cloud Deployment Script
set -e

echo "☁️  Modern Java Concepts - Cloud Deployment"
echo "==========================================="
echo ""

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_step() {
    echo -e "${BLUE}▶${NC} $1"
}

print_success() {
    echo -e "${GREEN}✓${NC} $1"
}

print_info() {
    echo -e "${YELLOW}ℹ${NC} $1"
}

# Step 1: GitHub Setup
setup_github() {
    print_step "Setting up GitHub repository..."
    echo ""
    echo "Please follow these steps:"
    echo "1. Go to https://github.com/new"
    echo "2. Create a new repository named: modern-java-concepts"
    echo "3. Make it public (for free deployments)"
    echo "4. Do NOT initialize with README (we already have one)"
    echo ""
    read -p "Press Enter when you've created the repository..."
    
    echo ""
    read -p "Enter your GitHub username: " GITHUB_USERNAME
    
    # Add GitHub remote
    git remote add origin "https://github.com/${GITHUB_USERNAME}/modern-java-concepts.git" 2>/dev/null || {
        git remote set-url origin "https://github.com/${GITHUB_USERNAME}/modern-java-concepts.git"
    }
    
    # Push to GitHub
    print_step "Pushing code to GitHub..."
    git branch -M main
    git push -u origin main
    
    print_success "Code pushed to GitHub!"
    echo "Repository URL: https://github.com/${GITHUB_USERNAME}/modern-java-concepts"
    echo ""
}

# Step 2: Railway Deployment
deploy_railway() {
    print_step "Deploying to Railway..."
    echo ""
    echo "Railway offers the easiest deployment with free tier!"
    echo ""
    echo "Option 1: Web Interface (Recommended)"
    echo "======================================"
    echo "1. Visit: https://railway.app/new/github"
    echo "2. Sign in with GitHub"
    echo "3. Select your repository: modern-java-concepts"
    echo "4. Railway will auto-detect the Dockerfile"
    echo "5. Click 'Deploy Now'"
    echo ""
    echo "Option 2: CLI Deployment"
    echo "========================"
    echo "1. Install Railway CLI:"
    echo "   npm install -g @railway/cli"
    echo ""
    echo "2. Login and deploy:"
    echo "   railway login"
    echo "   railway link"
    echo "   railway up"
    echo ""
    read -p "Press Enter to continue..."
}

# Step 3: Render Deployment
deploy_render() {
    print_step "Deploying to Render..."
    echo ""
    echo "Render offers free web services!"
    echo ""
    echo "Steps:"
    echo "======"
    echo "1. Visit: https://dashboard.render.com/new/web"
    echo "2. Connect your GitHub account"
    echo "3. Select repository: modern-java-concepts"
    echo "4. Service will be configured using render.yaml"
    echo "5. Click 'Create Web Service'"
    echo ""
    echo "Your app will be available at:"
    echo "https://modern-java-concepts.onrender.com"
    echo ""
    read -p "Press Enter to continue..."
}

# Step 4: Fly.io Deployment
deploy_fly() {
    print_step "Deploying to Fly.io..."
    echo ""
    
    if ! command -v flyctl &> /dev/null; then
        echo "Installing Fly CLI..."
        curl -L https://fly.io/install.sh | sh
        export FLYCTL_INSTALL="/home/$USER/.fly"
        export PATH="$FLYCTL_INSTALL/bin:$PATH"
    fi
    
    echo "1. Sign up for free account:"
    echo "   fly auth signup"
    echo ""
    echo "2. Launch application:"
    echo "   fly launch --now"
    echo ""
    echo "The fly.toml config is already set up!"
    echo ""
    read -p "Press Enter to continue..."
}

# Quick deployment commands
show_quick_commands() {
    print_step "Quick Deployment Commands"
    echo ""
    echo "After GitHub setup, use these commands:"
    echo ""
    echo "Railway (easiest):"
    echo "  railway login && railway up"
    echo ""
    echo "Fly.io:"
    echo "  fly launch --now"
    echo ""
    echo "Docker (local):"
    echo "  docker-compose up -d"
    echo ""
    echo "Your deployment files are ready:"
    echo "  ✓ Dockerfile"
    echo "  ✓ docker-compose.yml"
    echo "  ✓ railway.json"
    echo "  ✓ render.yaml"
    echo "  ✓ fly.toml"
    echo "  ✓ GitHub Actions workflow"
}

# Main menu
main() {
    while true; do
        echo ""
        echo "Select deployment step:"
        echo "1) Setup GitHub Repository"
        echo "2) Deploy to Railway (Recommended)"
        echo "3) Deploy to Render"
        echo "4) Deploy to Fly.io"
        echo "5) Show Quick Commands"
        echo "6) Exit"
        echo ""
        read -p "Enter choice [1-6]: " choice
        
        case $choice in
            1) setup_github ;;
            2) deploy_railway ;;
            3) deploy_render ;;
            4) deploy_fly ;;
            5) show_quick_commands ;;
            6) 
                print_success "Deployment guide complete!"
                exit 0
                ;;
            *) print_info "Invalid option" ;;
        esac
    done
}

# Check if git is configured
if ! git config user.email &> /dev/null; then
    print_info "Setting up Git configuration..."
    read -p "Enter your email for Git: " GIT_EMAIL
    read -p "Enter your name for Git: " GIT_NAME
    git config user.email "$GIT_EMAIL"
    git config user.name "$GIT_NAME"
fi

print_success "Git repository initialized and ready!"
echo ""
print_info "Let's deploy your application to the cloud!"
echo ""

main