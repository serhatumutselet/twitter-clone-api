# Twitter Clone API

A REST API for a small Twitter-like app, built with **Java 17 and Spring Boot**, with a React client to try it out. Users can register, log in, post tweets, comment, like and retweet.

![React client showing the feed](docs/screenshot.png)

## Highlights

- Stateless login with JWT; passwords are stored as BCrypt hashes
- Ownership rules: only the author can edit or delete a tweet. A comment can be deleted by its author or by the owner of the tweet
- Liking or retweeting twice counts once, backed by unique constraints in the database
- Request validation and one JSON error format
- 17 tests: service tests with Mockito and full request tests on an in-memory database

## Built with

Java 17 · Spring Boot 4 · Spring Security · Spring Data JPA · PostgreSQL · JJWT · JUnit 5 · Mockito · React 19 · Vite

## Run it

You need Java 17, Node.js and PostgreSQL with an empty database called `twitter_db`.

```bash
export DB_PASSWORD=your-postgres-password
export JWT_SECRET=any-random-text-of-at-least-32-characters
./mvnw spring-boot:run        # API on http://localhost:3000
```

```bash
cd frontend
npm install
npm run dev                   # client on http://localhost:3200
```

`DB_URL` and `DB_USERNAME` are optional. On Windows PowerShell use `$env:DB_PASSWORD="..."` and `.\mvnw.cmd`.

## Test it

```bash
./mvnw test                   # no PostgreSQL needed
```

## Endpoints

Every endpoint except `/register` and `/login` needs an `Authorization: Bearer <token>` header. Tokens last one hour.

| Method | Path | What it does |
| --- | --- | --- |
| POST | `/register` | Create an account (password of 8 to 72 characters) |
| POST | `/login` | Get a token |
| GET | `/user/me` | Current user |
| POST | `/tweet` | Post a tweet (up to 280 characters) |
| GET | `/tweet/findAll` | All tweets |
| GET | `/tweet/ownFeed` | My tweets |
| GET | `/tweet/findByUserId?userId=` | Tweets of one user |
| GET | `/tweet/findById?id=` | One tweet |
| PUT, DELETE | `/tweet/{id}` | Edit or delete my tweet |
| POST | `/comment` | Comment on a tweet |
| GET | `/comment/findByTweetId?tweetId=` | Comments of a tweet |
| PUT, DELETE | `/comment/{id}` | Edit or delete a comment |
| POST | `/like?tweetId=` | Like |
| POST | `/like/dislike?tweetId=` | Remove my like |
| GET | `/like/count?tweetId=`, `/like/isLiked?tweetId=` | Like count, and whether I liked it |
| POST | `/retweet?tweetId=` | Retweet |
| DELETE | `/retweet/{tweetId}` | Undo my retweet |
| GET | `/retweet/count?tweetId=`, `/retweet/isRetweeted?tweetId=` | Retweet count, and whether I retweeted it |

## Structure

`controller` → `service` → `repository`, with `dto` for requests, `entity` for the database, `config` for security and `exception` for error handling.

## Next steps

- Return 403 and 404 for permission and not-found errors, which are 400 today
- Paging for the feed

I started this as the final Spring Boot project of the Workintech Full Stack program.
