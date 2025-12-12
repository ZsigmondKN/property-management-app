# Project Overview
Android app for landlords using Regent Court Letting Agency

# Getting Started

You need a Mapbox API key:

1. Make an account at https://www.mapbox.com/, we signed up with university emails - no bank details required
2. Once you’re registered and through to the console, you’ll see a token in the top right - copy that
![Mapbox Token example](/docs/images/mapbox_token.png "Example mapbox dashboard screenshot")
3. In your local.properties file in the root of the repository, add this line:

```properties
MAPBOX_ACCESS_TOKEN=YOUR_TOKEN_HERE
```