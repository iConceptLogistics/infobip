(ns infobip.api.v3.email-test
  (:refer-clojure :exclude [send])
  (:require [clojure.test :refer [deftest is testing]]
            [infobip.api.v3.email :as email]
            [infobip.core :as core]
            [spy.core :as spy]))

(def cfg {:api-key "k" :base-url "https://x.api.infobip.com"})

(def valid-msg
  {:from    "noreply@example.com"
   :to      "user@example.com"
   :subject "Hello"
   :text    "Hi there"})

(defn- multipart-as-map
  "Reduce clj-http multipart vector to {field-name content} for easy assertion."
  [parts]
  (into {} (map (juxt :name :content)) parts))

(deftest send-test
  (testing "send posts to /email/3/send as multipart"
    (with-redefs [core/request (spy/stub {:messages []})]
      (is (= {:messages []} (email/send cfg valid-msg)))
      (is (spy/called-once? core/request))
      (let [[[_ method path req]] (spy/calls core/request)]
        (is (= :post method))
        (is (= "/email/3/send" path))
        (is (= {"from"    "noreply@example.com"
                "to"      "user@example.com"
                "subject" "Hello"
                "text"    "Hi there"}
               (multipart-as-map (:multipart req)))))))

  (testing "optional fields pass through; nil values are dropped"
    (with-redefs [core/request (spy/stub {})]
      (email/send cfg (assoc valid-msg
                             :cc   "cc@example.com"
                             :html "<p>hi</p>"
                             :text nil))
      (let [[[_ _ _ req]] (spy/calls core/request)
            parts (multipart-as-map (:multipart req))]
        (is (= "cc@example.com" (get parts "cc")))
        (is (= "<p>hi</p>" (get parts "html")))
        (is (not (contains? parts "text"))))))

  (testing "throws on missing required fields"
    (with-redefs [core/request (spy/stub nil)]
      (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Invalid input"
                            (email/send cfg {:from "a@b" :to "c@d"})))
      (is (spy/not-called? core/request)))))
