# Stage 1: Build the Vue.js application
FROM node:18-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
# Mem-build SPA statis ke dalam folder /app/dist
RUN npm run build

# Stage 2: Serve the application using Nginx Reverse Proxy
FROM nginx:alpine
# Menghapus konfigurasi default nginx
RUN rm /etc/nginx/conf.d/default.conf
# Menyalin konfigurasi custom proxy
COPY nginx.conf /etc/nginx/conf.d/default.conf
# Menyalin hasil build Vue.js ke dalam direktori publik Nginx
COPY --from=build /app/dist /usr/share/nginx/html
# Mengekspos port web standar
EXPOSE 80
# Menjalankan Nginx di foreground
CMD ["nginx", "-g", "daemon off;"]
