FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY index.html vite.config.js ./
COPY src ./src
COPY public ./public
ENV VITE_PRODUCTS_URL=http://localhost:8081
ENV VITE_IMAGES_URL=http://localhost:8082
ENV VITE_CONTENT_URL=http://localhost:8083
ENV VITE_SALES_URL=http://localhost:8084
RUN npm run build
FROM nginx:alpine
RUN printf '%s\n' 'server { listen 80; server_name localhost; root /usr/share/nginx/html; index index.html; location / { try_files $uri $uri/ /index.html; } }' > /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
