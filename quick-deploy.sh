#!/bin/bash

echo "🚀 Quick Deploy to Railway"
echo "========================="
echo ""
echo "This script will deploy your app to Railway in 3 steps!"
echo ""

# Check if Railway CLI is installed
if ! command -v railway &> /dev/null; then
    echo "Installing Railway CLI..."
    npm install -g @railway/cli
fi

echo "Step 1: Login to Railway"
echo "-------------------------"
echo "A browser window will open for authentication"
echo ""
railway login

echo ""
echo "Step 2: Initialize Railway Project"
echo "-----------------------------------"
railway link

echo ""
echo "Step 3: Deploy to Railway"
echo "-------------------------"
echo "Deploying your application..."
railway up

echo ""
echo "🎉 Deployment Complete!"
echo ""
echo "To view your deployed app, run:"
echo "  railway open"
echo ""
echo "To check logs, run:"
echo "  railway logs"
echo ""
echo "Your app endpoints:"
echo "  /actuator/health - Health check"
echo "  /api/users - User API"
echo "  /api/reactive/stream - Reactive streams"