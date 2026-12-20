# Virtual Wallet

[![CI](https://github.com/michalkudyk/virtual-wallet-spring-boot/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/michalkudyk/virtual-wallet-spring-boot/actions/workflows/ci.yml)

A Spring Boot REST API for simulating a single wallet with PLN, USD, EUR, GBP, CHF, JPY, gold (XAU) and silver (XAG). It records balance snapshots and transaction changes, supports trades against PLN and runs a daily USD trading simulation. It has no authentication or user isolation. Run it locally with simulated funds.

## Stack and architecture

Java 21, Spring Boot 3.3.13, Spring MVC, Spring Data JPA, Hibernate, MySQL 8, Lombok, Gradle 8.10.2 and springdoc OpenAPI. Tests use JUnit 5, Mockito and H2 in MySQL compatibility mode.

```text
WalletController -> DbFacade -> DbService -> WalletRepository / TransactionLoggerRepository
                                   |
TransactionScheduler --------------+-------> NBPService -> NBPClient -> NBP API
NBPController -----------------------------> NBPService
MetalController -> MetalService -> MetalClient -> Metals-API
```

For summaries, the facade delegates to `WalletSummaryService`, which reads the latest snapshot and requests quotes through the existing NBP and metal services. The facade maps entities to response DTOs. The database service handles balance changes, trades and history. Each wallet snapshot links to a transaction log. Both external clients use Spring's RestTemplate.

## Run locally

Install a JDK 21, set `JAVA_HOME` to it and start Docker with Compose. The Gradle wrapper is included. From the project root in Bash or Zsh, run

```sh
cp .env.example .env
```

Edit `.env` before starting MySQL. Use two different, nonempty passwords. For example, run `openssl rand -hex 24` separately for each. Keep the file private and use shell-compatible assignments.

| Variable | Local configuration |
| --- | --- |
| DB_URL | Defaults to `jdbc:mysql://localhost:3306/final` |
| DB_USERNAME | Defaults to `wallet`, the application user created by Compose |
| DB_PASSWORD | Required by Compose. Spring defaults to an empty password |
| MYSQL_ROOT_PASSWORD | Required for MySQL initialization only |
| METALS_API_KEY | Required for metal quotes and for summaries with a nonzero silver balance |

Compose reads `.env` automatically. Export the application variables for Gradle in a subshell so the root password stays out of the application environment.

```sh
docker compose up -d --wait
(
  . ./.env
  export DB_URL DB_USERNAME DB_PASSWORD METALS_API_KEY
  ./gradlew bootRun
)
```

MySQL listens on `127.0.0.1:3306`. Hibernate updates the schema on startup. Open [Swagger UI](http://localhost:8080/swagger-ui.html) or the [OpenAPI JSON](http://localhost:8080/v3/api-docs). Stop Spring with Ctrl+C and run `docker compose down`. The named volume retains data and initial credentials between runs.

## First transaction

On an empty database, the first balance change initializes a zero wallet and fetches the latest USD ask rate. The initial amount is ignored. Use the rate update endpoint to initialize explicitly, then add PLN.

```sh
curl -X PUT http://localhost:8080/wallet/update_pln_usd_exchange_rate
curl -X POST http://localhost:8080/wallet/change_pln \
  -H 'Content-Type: application/json' -d '{"value":1000}'
curl http://localhost:8080/wallet/state_history
```

## Wallet valuation

```sh
curl http://localhost:8080/wallet/summary
```

The response contains the latest wallet snapshot (`state`), its value in PLN (`totalPln`) and the server's date of calculation (`valuationDate`, YYYY-MM-DD). The quote publication dates can be earlier. An empty wallet returns zero balances and a zero total without creating records or contacting either API.

The summary adds PLN, foreign currency balances at NBP table C bid rates and gold at the NBP price per gram, following the wallet's gold sale calculation. Silver uses the [Metals-API USD quote](https://metals-api.com/documentation) in ounces per dollar. Its PLN value is the silver balance divided by that quote and multiplied by the NBP USD bid. Only nonzero positions need quotes. The total is rounded to two decimal places using half-up rounding.

The summary and conversion preview share one cached [NBP table C](https://api.nbp.pl/api/exchangerates/tables/c/last/1?format=json). On a cache miss the application fetches all currency quotes in one HTTP request, regardless of the number of currencies held. A PLN-only wallet skips that request. Gold and silver still use their own price feeds.

## Exchange history and conversion preview

```sh
curl 'http://localhost:8080/exchange/history/USD?days=30'
curl 'http://localhost:8080/exchange/convert?from=PLN&to=USD&amount=1000'
curl 'http://localhost:8080/exchange/convert?from=EUR&to=USD&amount=50'
```

History uses the last 1 to 255 published quotations (default 30). Weekends and holidays without a publication do not count. The response includes `code`, the number of returned quotes (`days`) and `quotes` ordered from oldest to newest. Each of `bid` and `ask` contains `min`, `max`, `average` and `changePercent`. Percentage change is `100 × (last − first) / first`, or zero for a single quote. History is cached by currency and window size.

The preview accepts a positive `amount` and currency codes from table C or PLN. It returns `from`, `to`, `sourceAmount`, `targetAmount`, the target units per source unit (`rate`) and the table's `effectiveDate`. It never writes to the wallet.

| Direction | Calculation |
| --- | --- |
| PLN to foreign currency | Divide by the target ask |
| Foreign currency to PLN | Multiply by the source bid |
| Two different foreign currencies | Multiply by the source bid and divide by the target ask |
| Same currency | Use a rate of 1 |

The final amount is rounded to two decimal places. Out-of-range windows and nonpositive amounts return HTTP 400.

## REST endpoints

All paths are relative to `http://localhost:8080`. POST requests accept JSON such as `{"value":10.5}`. Balance changes take a signed amount. Trades take a nonnegative quantity of the asset in the path. Successful writes return a wallet snapshot except for cancellation, which returns an empty 200 response.

| Method | Path | Action |
| --- | --- | --- |
| GET | `/wallet/summary` | Get current balances, total PLN value and valuation date |
| GET | `/wallet/state_history` | List wallet snapshots |
| GET | `/wallet/state/{id}` | Fetch one snapshot |
| GET | `/wallet/transaction_history` | List transaction logs |
| GET | `/wallet/transaction/{id}` | Fetch one transaction log |
| PUT | `/wallet/update_pln_usd_exchange_rate` | Refresh the stored USD ask rate |
| DELETE | `/wallet/cancel_transaction` | Remove the last wallet state and its linked log |
| POST | `/wallet/change_pln` | Adjust the PLN balance |
| POST | `/wallet/change_usd` | Adjust the USD balance |
| POST | `/wallet/change_eur` | Adjust the EUR balance |
| POST | `/wallet/change_gbp` | Adjust the GBP balance |
| POST | `/wallet/change_chf` | Adjust the CHF balance |
| POST | `/wallet/change_jpy` | Adjust the JPY balance |
| POST | `/wallet/change_xau` | Adjust the XAU balance |
| POST | `/wallet/change_xag` | Adjust the XAG balance |
| POST | `/wallet/buy_usd` | Buy USD with PLN |
| POST | `/wallet/buy_eur` | Buy EUR with PLN |
| POST | `/wallet/buy_gbp` | Buy GBP with PLN |
| POST | `/wallet/buy_chf` | Buy CHF with PLN |
| POST | `/wallet/buy_jpy` | Buy JPY with PLN |
| POST | `/wallet/buy_xau` | Buy XAU with PLN |
| POST | `/wallet/sell_usd` | Sell USD for PLN |
| POST | `/wallet/sell_eur` | Sell EUR for PLN |
| POST | `/wallet/sell_gbp` | Sell GBP for PLN |
| POST | `/wallet/sell_chf` | Sell CHF for PLN |
| POST | `/wallet/sell_jpy` | Sell JPY for PLN |
| POST | `/wallet/sell_xau` | Sell XAU for PLN |
| GET | `/exchange/history/{code}?days=30` | Get historical quotes and bid/ask statistics |
| GET | `/exchange/convert?from=PLN&to=USD&amount=1000` | Preview a conversion without trading |
| GET | `/exchange/full_information/{code}` | Get NBP table C rates for a currency such as USD |
| GET | `/exchange/full_information` | Get the latest NBP gold price |
| GET | `/metal_exchange/full_information` | Get the latest USD-based metal rates |

A missing or null `value`, a negative trade quantity or insufficient funds returns HTTP 400. Looking up an unknown wallet state or transaction ID returns HTTP 404.

## Market data and scheduler

[NBP API](https://api.nbp.pl/) supplies ask rates for purchases, bid rates for sales and the gold price for both XAU operations. Latest quote requests use `/last/1?format=json` to obtain the most recent publication, including on weekends and holidays.

Spring Cache stores quotes in local Caffeine caches for 10 minutes after each write, with up to 128 entries per cache. Currency keys are case-insensitive. Gold and Metals-API quotes each have a separate cache. Exceptions are not cached. Each summary reads the wallet from the database, so balance changes are visible immediately.

[Metals-API](https://metals-api.com/) supplies XAU, XAG, XPD, XPT and XRH quotes with USD as the base. This endpoint requires a key. The wallet uses NBP for gold trades and supports direct silver balance changes only.

`TransactionScheduler.activate()` runs every day at 10:00 in the JVM time zone (`@Scheduled(cron = "0 0 10 * * *")`). It refreshes the USD ask rate and reads the latest snapshot. If the rate exceeds 3.7, it attempts to sell half the USD balance, truncated to whole units. The purchase runs independently of that threshold. It divides the PLN balance in the same snapshot by the USD ask rate, rounds down to whole dollars and buys half that quantity, rounded down again.

## Tests and build

GitHub Actions runs `./gradlew clean test` on Java 21 for pushes and pull requests targeting `main`. With JDK 21 active locally, run

```sh
./gradlew clean test
./gradlew build
```

The tests use an in-memory H2 database and require no MySQL server or API credentials. The HTTP integration test starts the application on a random port and checks Swagger UI and the OpenAPI paths. Gradle writes the test report to `build/reports/tests/test/index.html` and the executable JAR to `build/libs/`.
