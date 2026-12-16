## Database configuration

The application uses MySQL.

1. Create a MySQL database:

```sql
CREATE DATABASE testphones;
```

2. Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`.

3. Configure the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL of the MySQL database |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |

Example for a local environment:

```bash
export DB_URL=jdbc:mysql://localhost:3306/testphones
export DB_USERNAME=root
export DB_PASSWORD=your_password
```

Do not commit real database credentials to the repository.

## Start application
./mvnw spring-boot:run

## Open:
http://localhost:8080/login



## SetUp ngrok
brew install ngrok
1) Registration https://ngrok.com/
2) Go to https://dashboard.ngrok.com/get-started/your-authtoken
3) Copy Your_Authtoken
4) Run 
  ngrok config add-authtoken Your_Authtoken
5) ./mvnw spring-boot:run
6) ngrok http 8080 
  => See app_url = https://xxxx-xxxx.ngrok-free.app

## SetUp cloudflared
1) brew install cloudflared
2) cloudflared tunnel --url http://localhost:8080
3) See https://patterns-compact-regarded-arrange.trycloudflare.com
