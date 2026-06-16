(ns infobip.core
  (:require [clj-http.client :as http]
            [malli.core :as m]
            [malli.error :as me]))

(def CfgSchema
  [:map {:closed false}
   [:api-key  :string]
   [:base-url :string]])

(def default-http-opts
  {:socket-timeout     10000
   :connection-timeout 5000
   :throw-exceptions   false
   :as                 :json
   :coerce             :always})

(defn validate!
  "Validate `value` against `schema`. Throws ex-info with humanized errors on failure."
  [schema value]
  (when-let [err (some-> (m/explain schema value) me/humanize)]
    (throw (ex-info "Invalid input"
                    {:type   ::validation
                     :errors err}))))

(defn request
  "Issue an authenticated HTTP request to Infobip.

  `cfg`    - {:api-key :base-url & {:http-opts}}
  `method` - :get/:post/...
  `path`   - URL path beginning with `/`
  `req`    - clj-http request map (e.g. :form-params, :multipart)

  Returns parsed body on 2xx, throws ex-info with :status, :body, :url otherwise."
  [cfg method path req]
  (validate! CfgSchema cfg)
  (let [{:keys [api-key base-url http-opts]} cfg
        url  (str base-url path)
        opts (merge default-http-opts
                    {:method  method
                     :url     url
                     :headers {"Authorization" (str "App " api-key)}}
                    req
                    http-opts)
        {:keys [status body]} (http/request opts)]
    (if (<= 200 status 299)
      body
      (throw (ex-info (str "Infobip request failed: " status)
                      {:type   ::http-error
                       :status status
                       :body   body
                       :url    url})))))
