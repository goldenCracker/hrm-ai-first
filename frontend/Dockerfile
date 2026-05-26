# syntax=docker/dockerfile:1.7

FROM node:24-alpine AS build
WORKDIR /workspace

RUN npm install -g npm@11.6.0

COPY package*.json ./
RUN npm ci

COPY . .
RUN npm run build

FROM nginx:1.29-alpine

COPY nginx/default.conf /etc/nginx/conf.d/default.conf
COPY --from=build /workspace/dist/frontend/browser/ /usr/share/nginx/html/

EXPOSE 80
