# Deployment Guide

This repo is ready for a two-service deployment:

- Backend: Render, Docker, Spring Boot
- Frontend: Vercel, Vite React
- Database: MySQL on Render as a private service

## 1. Deploy Backend And MySQL On Render

Fastest path: use the `render.yaml` Blueprint in this repo.

1. Open Render Dashboard, choose **New > Blueprint**.
2. Select this GitHub repo: `Narasimhan05/digital-complaint-system`.
3. Keep the generated services:
   - `digital-complaint-mysql`
   - `digital-complaint-backend`
4. Deploy. MySQL can take a few minutes on the first boot. If the backend starts before MySQL is ready and fails once, redeploy the backend after MySQL is live.
5. Open the backend URL and test:
   - `https://YOUR-BACKEND.onrender.com/api/health`
   - `https://YOUR-BACKEND.onrender.com/swagger-ui.html`

Render MySQL uses a private service and a persistent disk. Keep the backend and MySQL in the same Render workspace so the backend can reach `digital-complaint-mysql:3306`.

## 2. Deploy Frontend On Vercel

1. Open Vercel Dashboard, choose **Add New > Project**.
2. Import `Narasimhan05/digital-complaint-system`.
3. Set:
   - Framework Preset: **Vite**
   - Root Directory: `frontend`
   - Build Command: `npm run build`
   - Output Directory: `dist`
4. Add this environment variable for Production and Preview:

```text
VITE_API_URL=https://YOUR-BACKEND.onrender.com
```

The frontend automatically appends `/api`, so both `https://YOUR-BACKEND.onrender.com` and `https://YOUR-BACKEND.onrender.com/api` work.

5. Deploy.

## 3. Tighten CORS After Vercel Is Live

For the fastest first deploy, the backend accepts Vercel preview domains through:

```text
ALLOWED_ORIGIN_PATTERNS=https://*.vercel.app
```

After you get the final Vercel URL, add this exact variable on Render and redeploy the backend:

```text
ALLOWED_ORIGINS=https://YOUR-FRONTEND.vercel.app
```

## 4. Interview Demo Checklist

1. Visit the frontend Vercel URL.
2. Register an admin from the register/admin path or call `/api/auth/register-admin`.
3. Register a normal user.
4. Raise a complaint as the user.
5. Log in as admin and show:
   - Dashboard statistics
   - Complaint assignment
   - Status updates
   - SLA escalation concept
   - Swagger API docs

## Troubleshooting

- Backend health fails: check Render logs and confirm MySQL is live.
- Database connection fails: confirm the JDBC URL uses `digital-complaint-mysql:3306` and the generated MySQL password is referenced by the backend.
- Frontend cannot call backend: confirm `VITE_API_URL` is set on Vercel and redeploy the frontend.
- Browser shows CORS errors: add the exact Vercel URL to `ALLOWED_ORIGINS` on Render, then redeploy the backend.
