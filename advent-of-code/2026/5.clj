(ns day4
  (:require [clojure.string :as str]))

(defn parse-op [token]
  (condp re-matches token
    #"(\d+)" :>> (fn [[_ n]] {:op :insert, :n (parse-long n)})
    #"\*(\d+)" :>> (fn [[_ n]] {:op :mul, :n (parse-long n)})
    #"/(\d+)" :>> (fn [[_ n]] {:op :div, :n (parse-long n)})
    #"(\d+)->(\d+)" :>> (fn [[_ a b]] {:op :translate, :a (parse-long a), :b (parse-long b)})
    #"oct" {:op :oct}
    #"bksp" {:op :bksp}
    (throw (ex-info "unknown op" {:token token}))))

(defn tokenize [s]
  (-> s
      ; remove [] chars
      (str/replace #"[\[\]]" "")
      (str/split #" ")))

(defn parse [s]
  (mapv parse-op (tokenize s)))

; generate all combos

; execute all combos

(comment
  (def ex1 "[9] [*9] [/2] [1->9] [oct] [bksp]")
  (parse ex1))
