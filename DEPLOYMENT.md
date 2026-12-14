# Digital Complaint System: from GitHub to a live demo

Use a fresh database and fictional complaints. Keep your existing database and
any currently deployed app untouched. Do not import real complaint data into
this public portfolio demo.

## 1. Verify the changes before publishing

Start with GitHub `main` and apply the changes on a separate branch. The release
removes public administrator signup, checks ownership for complaint details and
history, requires a fresh JWT signing secret, and removes wildcard Vercel CORS
defaults. It leaves normal user signup available.

In Windows PowerShell, from the repository root:

```powershell
git status --short
git switch -c deployment-readiness
```

If using the deployment ZIP, extract its contents into this repository root
after switching branches. Review `git diff` and `git status --short`.
Do not overwrite unrelated uncommitted changes.

Run from the repository root with Java 17+, Maven and Node installed:

```powershell
mvn -f backend/pom.xml clean verify
npm --prefix frontend ci
npm --prefix frontend run build
```

Stop if either build fails. On Windows use Maven itself, not the repository's
`mvnw.cmd`, which delegates to a system Maven installation. Once both pass,
commit only the reviewed changes and publish the tested branch or merge it
through a pull request. Do not deploy the original, unpatched commit.

## 2. Create MySQL and the API on Railway

1. In [Railway](https://railway.com), create a project and add the
   [MySQL template](https://docs.railway.com/databases/mysql). Name its
   service `MySQL` to match the references below. Use a fresh database for demo
   data. Keep its volume attached and remove the public TCP proxy if the
   template created one. The API and database should be in the same project
   and environment, communicating over the private network.
2. Add an API service from the GitHub repository and select the **tested**
   branch. In the service settings use root directory `/backend`; the
   Dockerfile there builds and starts Spring Boot. Use public HTTP networking
   for the API only. The app binds to Railway's `PORT` variable.
3. In the API service's Variables tab set the following. If your MySQL
   service has a different name, use that name in the references.

| API variable | Value |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC` |
| `SPRING_DATASOURCE_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `SPRING_DATASOURCE_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `JWT_SECRET` | A new cryptographically random value, at least 32 bytes. Generate and store it privately; never commit it. |
| `BOOTSTRAP_ADMIN_EMAIL` | An unused email for your one-time initial admin. |
| `BOOTSTRAP_ADMIN_PASSWORD` | A new random 16–72 byte password for the one-time setup. Record it privately. |
| `ALLOWED_ORIGINS` | Set to the exact Vercel URL in step 3. Until then, its default permits local development only. |

For example, generate a signing value on your own computer with Node:
`node -e "console.log(require('node:crypto').randomBytes(32).toString('hex'))"`.
Paste it only into Railway Variables. For a persistent deployment, use a
dedicated least-privileged database account rather than relying on the
template's administrative credentials. Enable TLS if the database is ever
moved outside the private network and follow that provider's JDBC guide.

4. Set healthcheck path `/api/health`. Deploy and wait for a successful
   startup, then generate the API domain. Visiting
   `https://YOUR-API.up.railway.app/api/health` should return JSON with
   `"status": "ok"`. First boot can take longer while MySQL initializes.
5. Check the API logs for confirmation that the first admin was created.
   Remove both bootstrap variables and redeploy. The admin account is stored
   in MySQL, so removing the setup variables does not remove the account.

## 3. Deploy the Vite frontend on Vercel

Import the same tested code in [Vercel](https://vercel.com/docs/frameworks/frontend/vite).
Select **Vite**, root directory `frontend`, build command `npm run build`,
and output directory `dist`. Set the Production environment variable
`VITE_API_URL` to `https://YOUR-API.up.railway.app`. The frontend adds `/api`
itself. Deploy and copy the stable Vercel domain.

Back in Railway set `ALLOWED_ORIGINS=https://YOUR-APP.vercel.app` and deploy
the variable change. Use the origin only: no trailing slash or path. Leave
`ALLOWED_ORIGIN_PATTERNS` unset. Vercel variables are build-time settings;
redeploy the frontend if you change `VITE_API_URL`.

## 4. Verify the live application before sharing the link

- Open the Vercel URL in a private window. Register a fictional user, sign
  out, sign back in and create a sample complaint.
- Confirm the owner can see the complaint and its history. Confirm another
  test user cannot see either, and cannot use admin features.
- Sign in with the privately created admin account, review the complaint, update
  its status, then verify the new status and history as the owner.
- Restart the API and confirm that the record persists. Open a deep link from
  a fresh tab and check that React routing still works.

If the API does not start, look at Railway logs before touching the frontend.
For a browser CORS error, recheck the exact Vercel origin and redeploy the
API. If all API requests go to Vercel, recheck `VITE_API_URL` and rebuild.
Never paste passwords, signing secrets or database URLs containing credentials
into chat or screenshots.

This is a demo setup. [Railway free services](https://docs.railway.com/pricing/free-plan)
can sleep and stop when their resource allowance runs out. Do not rely on this
setup for real complaints or time-sensitive escalation; an always-on service,
audited access controls, schema migrations, monitoring and database backups
are needed before real use.
