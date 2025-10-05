# 🖥️ VNC Setup Guide for JavaFX Testing in Eclipse Che

## What I've Configured

Your `devfile.yaml` now includes:
- **Automatic VNC server startup** when workspace starts
- **Desktop environment** with Fluxbox window manager  
- **Display :0** configured for JavaFX applications
- **Public endpoint** on port 6080 for web-based VNC access

## How to Access VNC Desktop

### Step 1: Start Your Eclipse Che Workspace
When you start your workspace, VNC will automatically start due to the `postStart` event.

### Step 2: Access the VNC Desktop
1. In Eclipse Che, look for **"6080-desktop-ui"** endpoint
2. Click on it to open the VNC desktop in your browser
3. You should see a desktop environment with a simple window manager

### Step 3: Manual VNC Start (if needed)
If VNC doesn't start automatically:
```bash
# Run this command in Eclipse Che terminal
start-vnc
```

## Testing JavaFX with Display

Once VNC is running, your JavaFX tests should work normally:

```bash
# This will now work with the VNC display
mvn test

# Or run specific UI tests
mvn test -Dtest="ui.NewPoolControllerTest"
```

## Troubleshooting

### If VNC endpoint is not accessible:
1. Check that the workspace is running
2. Look for the "6080-desktop-ui" endpoint in Eclipse Che
3. Try running `start-vnc` command manually

### If tests still fail:
1. Verify DISPLAY is set: `echo $DISPLAY` (should show `:0`)
2. Check VNC is running: `ps aux | grep vnc`
3. Test with a simple GUI app: `DISPLAY=:0 xterm`

### Common Issues:
- **Port not exposed**: Make sure Eclipse Che properly exposes port 6080
- **No window manager**: The desktop might appear black - this is normal with Fluxbox
- **Security**: VNC is configured without password for simplicity

## What This Enables

✅ **Real JavaFX testing** - Tests can interact with actual UI components  
✅ **Visual debugging** - You can watch tests run in real-time  
✅ **Manual testing** - Run your JavaFX app visually in the browser  
✅ **Development** - Code and test UI components with immediate feedback  

Your JavaFX tests should now pass because they have a real display to render to!