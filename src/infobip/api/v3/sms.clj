(ns infobip.api.v3.sms
  "Wraps Infobip's SMS API (v3 send, v1 preview).

  Schemas mirror Infobip's actual JSON shape. They are permissive
  (`:closed false`) so any extra Infobip-supported fields pass through
  to the API untouched (e.g. `:bulkId`, `:sendAt`, `:validityPeriod`)."
  (:refer-clojure :exclude [send])
  (:require [infobip.core :as core]))

(def SendSchema
  [:map {:closed false}
   [:messages
    [:sequential
     [:map {:closed false}
      [:destinations
       [:sequential
        [:map {:closed false}
         [:to :string]]]]
      [:content
       [:map {:closed false}
        [:text :string]]]]]]])

(def PreviewSchema
  [:map {:closed false}
   [:text :string]])

(defn send
  "Send one or more SMS messages.

  `body` mirrors Infobip's request shape:
    {:messages [{:sender       \"...\"            ; optional
                 :destinations [{:to \"+...\"}]
                 :content      {:text \"...\"}}]}"
  [cfg body]
  (core/validate! SendSchema body)
  (core/request cfg :post "/sms/3/messages"
                {:form-params body :content-type :json}))

(defn preview
  "Preview an SMS message body before sending.

  `body` is `{:text \"...\"}` (plus any optional Infobip preview fields)."
  [cfg body]
  (core/validate! PreviewSchema body)
  (core/request cfg :post "/sms/1/preview"
                {:form-params body :content-type :json}))
