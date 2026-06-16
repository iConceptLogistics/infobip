(ns infobip.api.v3.email
  "Wraps Infobip's Email API (v3 send).

  Email send uses `multipart/form-data` rather than JSON. The schema
  validates the required fields only; extra Infobip-supported fields
  (e.g. `:cc`, `:bcc`, `:bulkId`, `:replyTo`) pass through unchanged."
  (:refer-clojure :exclude [send])
  (:require [infobip.core :as core]))

(def SendSchema
  [:map {:closed false}
   [:from    :string]
   [:to      :string]
   [:subject :string]])

(defn- ->multipart
  "Coerce a flat message map into clj-http's multipart format,
  dropping nil values."
  [m]
  (into []
        (keep (fn [[k v]]
                (when (some? v)
                  {:name (name k) :content (str v)})))
        m))

(defn send
  "Send an email.

  `msg` is a flat map. Required keys:
    :from    sender address
    :to      recipient address
    :subject subject line

  Common optional keys: :text, :html, :cc, :bcc, :bulkId, :replyTo."
  [cfg msg]
  (core/validate! SendSchema msg)
  (core/request cfg :post "/email/3/send"
                {:multipart (->multipart msg)}))
