# infobip-client

A minimal Clojure wrapper around [Infobip](https://www.infobip.com/)'s SMS and
Email APIs.

- Namespaces mirror the Infobip API path (`infobip.api.v3.sms`, `infobip.api.v3.email`).
- Every public function takes an explicit `cfg` map as its first argument; no global state.
- Inputs are validated up-front with [malli](https://github.com/metosin/malli).
  Schemas are permissive: required fields are checked, but extra Infobip-supported
  fields pass through to the API untouched.
- HTTP errors surface as `ex-info` with `:status`, `:body`, and `:url`.

## Installation

`deps.edn`:

```clojure
{:deps {com.example/infobip-client {:git/url "https://github.com/your-org/infobip-client"
                                    :git/sha "..."}}}
```

## Configuration

Every call takes a config map:

```clojure
(def cfg
  {:api-key  "YOUR_API_KEY"
   :base-url "https://xxxxx.api.infobip.com"})  ;; per-account base URL
```

Optional: pass `:http-opts` to override clj-http defaults (e.g. timeouts).

## SMS

### Send

```clojure
(require '[infobip.api.v3.sms :as sms])

(sms/send cfg
  {:messages [{:sender       "Acme"
               :destinations [{:to "+15555550100"}]
               :content      {:text "Hello from Clojure"}}]})
;; => {:bulkId "..." :messages [...]}
```

The schema only requires `:messages → :destinations → :to` and `:messages →
:content → :text`. Any other Infobip fields (`:sender`, `:bulkId`, `:sendAt`,
`:validityPeriod`, etc.) pass through unchanged.

### Preview

```clojure
(sms/preview cfg {:text "Hello {{name}}, your code is {{code}}"})
;; => {:originalText "..." :previews [...]}
```

## Email

```clojure
(require '[infobip.api.v3.email :as email])

(email/send cfg
  {:from    "noreply@example.com"
   :to      "user@example.com"
   :subject "Welcome"
   :text    "Hi there"
   :html    "<p>Hi there</p>"
   :cc      "team@example.com"})
```

The Infobip Email send endpoint uses `multipart/form-data`; this library
handles the encoding for you. Required keys are `:from`, `:to`, and `:subject`.
Any additional keys are forwarded as multipart fields with `nil` values dropped.

## Error handling

```clojure
(try
  (sms/send cfg body)
  (catch clojure.lang.ExceptionInfo e
    (case (:type (ex-data e))
      :infobip.core/validation (println "Bad input:" (:errors (ex-data e)))
      :infobip.core/http-error (println "Infobip returned"
                                        (:status (ex-data e))
                                        (:body   (ex-data e)))
      (throw e))))
```

## Development

This project uses [mise](https://mise.jdx.dev/) for Java/Clojure tool
management:

```bash
mise install
clojure -M:test       # run kaocha
```

CI runs the same `clojure -M:test` on push and PR via GitHub Actions.
