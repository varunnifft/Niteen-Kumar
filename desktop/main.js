const { app, BrowserWindow, Menu, shell } = require('electron');
const path = require('path');

function createWindow() {
  const win = new BrowserWindow({
    width: 1366, height: 860, minWidth: 900, minHeight: 600,
    title: 'Stove Heating Module',
    backgroundColor: '#f3f1ee',
    webPreferences: {
      contextIsolation: true,
      nodeIntegration: false,
      // Lets the page call the plant REST/JSON gateway (http://<PC-IP>:8787/tags) without browser CORS blocks
      webSecurity: false
    }
  });
  win.loadFile(path.join(__dirname, 'www', 'index.html'));
  // Open external links in the normal browser, not inside the app
  win.webContents.setWindowOpenHandler(({ url }) => { shell.openExternal(url); return { action: 'deny' }; });
}

Menu.setApplicationMenu(null);
app.whenReady().then(createWindow);
app.on('window-all-closed', () => app.quit());
