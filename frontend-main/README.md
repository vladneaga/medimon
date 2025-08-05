# MEDIMON FRONTEND

This Vue.js application with Vuetify serves as frontend for the Medimon App. It visualizes data of vital-parameters sent via STOMP over websocket and provides pages for management of entities in the system. 

## ❗️ Important Links

- 🏬 [Backend Repository](https://git.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/backend)
- 🎮 [Client Repository](https://git.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/client)

## 💿 Install

Set up your project using your preferred package manager. Use the corresponding command to install the dependencies:

| Package Manager                                                | Command        |
|---------------------------------------------------------------|----------------|
| [yarn](https://yarnpkg.com/getting-started)                   | `yarn install` |
| [npm](https://docs.npmjs.com/cli/v7/commands/npm-install)     | `npm install`  |
| [pnpm](https://pnpm.io/installation)                          | `pnpm install` |
| [bun](https://bun.sh/#getting-started)                        | `bun install`  |

After completing the installation, your environment is ready for development.

## 💡 Usage

This section covers how to start the development server and build your project for production.

### Starting the Development Server

To start the development server with hot-reload, run the following command. The server will be accessible at [http://localhost:3000](http://localhost:3000):

```bash
npm run dev
```

(Repeat for yarn, pnpm, and bun with respective commands.)

### Building for Production

To build your project for production, use:

```bash
npm run build
```

(Repeat for yarn, pnpm, and bun with respective commands.)

Once the build process is completed, your application will be ready for deployment in a production environment.

## 🐳 Docker Deployment

### 1. Build Image

```bash
docker build -t medimon-frontend .
```

### 2. Run Container
```bash
docker run -d -p 3000:80 --name medimon-frontend medimon-frontend
```
Access: http://localhost:3000

### 3. Backend Configuration
Default NGINX config routes `/data` to:
```nginx
proxy_pass http://host.docker.internal:8080;
```

#### For Docker Compose:
1. Use this config in `nginx.conf.local` (uncomment the backend block and comment the existing one):
```nginx
location /data {
    proxy_pass http://backend:8080;
}
```
2. Ensure your backend service is named `backend` in the Docker Compose network.

## 🤖 GitLab CI Deployment

The GitLab CI pipeline automatically builds and deploys the frontend image to the registry.
**Manual Deployment from Registry:**
```bash
docker pull registry.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/frontend
docker run -d -p 80:80 registry.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/frontend
```

## ⚙️ Configuration Files
| File               | Purpose                                |
|--------------------|----------------------------------------|
| Dockerfile         | Frontend image definition              |
| nginx.conf.local   | NGINX reverse proxy configuration      |
| .gitlab-ci.yml     | CI/CD pipeline configuration           |

## 📑 License
[MIT](http://opensource.org/licenses/MIT)

Copyright (c) 2016-present Vuetify, LLC
