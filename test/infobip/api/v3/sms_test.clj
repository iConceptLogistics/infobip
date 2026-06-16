(ns infobip.api.v3.sms-test
  (:refer-clojure :exclude [send])
  (:require [clojure.test :refer [deftest is testing]]
            [infobip.api.v3.sms :as sms]
            [infobip.core :as core]
            [spy.core :as spy]))

(def cfg {:api-key "k" :base-url "https://x.api.infobip.com"})

(def valid-body
  {:messages [{:destinations [{:to "+15555550100"}]
               :content      {:text "hi"}}]})

(deftest send-test
  (testing "send posts to /sms/3/messages with the given body"
    (with-redefs [core/request (spy/stub {:bulkId "abc"})]
      (is (= {:bulkId "abc"} (sms/send cfg valid-body)))
      (is (spy/called-once? core/request))
      (is (spy/called-with? core/request
                            cfg :post "/sms/3/messages"
                            {:form-params valid-body :content-type :json}))))

  (testing "extra fields pass through (permissive schema)"
    (with-redefs [core/request (spy/stub {})]
      (let [body (assoc-in valid-body [:messages 0 :sender] "Acme")]
        (sms/send cfg body)
        (is (spy/called-with? core/request
                              cfg :post "/sms/3/messages"
                              {:form-params body :content-type :json})))))

  (testing "throws ex-info on missing required fields"
    (with-redefs [core/request (spy/stub nil)]
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Invalid input"
                            (sms/send cfg {})))
      (is (spy/not-called? core/request)))))

(deftest preview-test
  (testing "preview posts to /sms/1/preview with the given body"
    (with-redefs [core/request (spy/stub {:previews []})]
      (let [body {:text "Hello {{name}}"}]
        (is (= {:previews []} (sms/preview cfg body)))
        (is (spy/called-with? core/request
                              cfg :post "/sms/1/preview"
                              {:form-params body :content-type :json})))))

  (testing "throws on invalid input"
    (with-redefs [core/request (spy/stub nil)]
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Invalid input"
                            (sms/preview cfg {:text 42})))
      (is (spy/not-called? core/request)))))
