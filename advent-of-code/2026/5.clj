(ns day5
  (:require [clojure.string :as str]
            [clojure.math.combinatorics :as combo]
            [clojure.test :refer [deftest is are]]
            [util :refer [spy spy->]]))

(defn parse-op [token]
  (condp re-matches token
    #"(\d+)" :>> (fn [[_ n]] {:op :insert, :n (parse-long n)})
    #"\*(\d+)" :>> (fn [[_ n]] {:op :mul, :n (parse-long n)})
    #"/(\d+)" :>> (fn [[_ n]] {:op :div, :n (parse-long n)})
    #"(\d+)->(\d+)" :>> (fn [[_ a b]] {:op :replace, :a a, :b b})
    #"oct" {:op :oct}
    #"bksp" {:op :bksp}
    (throw (ex-info "unknown op" {:token token}))))

(defn tokenize [s]
  (-> s
      (str/trim)
      ; remove [] chars
      (str/replace #"[\[\]]" "")
      (str/split #" ")))

(defn parse [s]
  (mapv parse-op (tokenize s)))

(defn apply-op [state {:keys [op n a b]}]
  (case op
    :insert (+ n (* 10 state))
    :mul (* state n)
    :div (quot state n)
    :replace (parse-long (str/replace (str state) a b))
    ; rewrite the number in base 8, then read those digits as decimal: 100 -> "144" -> 144
    :oct (parse-long (Long/toString state 8))
    :bksp (quot state 10)
    (throw (ex-info "unknown op" {:op op}))))

; restrict to <9999. ops that go above, return the input. so a no-op.
(defn apply-op2 [state instruction]
  (let [res (apply-op state instruction)]
    (if (> res 9999)
      state
      res)))

(defn execute [ops]
  (reduce apply-op 0 ops))

;; every sequence of 1 to n presses, in any order, where an op can repeat
(defn combos-up-to [ops n]
  (mapcat #(combo/selections ops %) (range 1 (inc n))))

(defn solve1 [s]
  (->> (combos-up-to (parse s) 3)
       (mapv execute)
       (distinct)
       (reduce +)))

;; the values one button press away from value
(defn next-values [ops value]
  (map #(apply-op2 value %) ops))

;; every node reachable from start, where (neighbors node) returns the nodes one step away.
;; a node is marked seen when it is pushed, so only unseen nodes ever enter the stack.
;; the stack is a vector (peek/pop take from the end); order doesn't matter because
;; we only want the set.
(defn reachable [neighbors start]
  (loop [seen  #{start}
         stack [start]]
    (if (empty? stack)
      seen
      (let [unseen (remove seen (distinct (neighbors (peek stack))))]
        (recur (into seen unseen)
               (into (pop stack) unseen))))))

;; every value reachable from 0 by pressing buttons any number of times.
;; apply-op2 caps values at 9999, so the search terminates.
(defn reachable-values [ops]
  (reachable (partial next-values ops) 0))

(defn solve2 [s]
  (->> (parse s)
       (reachable-values)
       (reduce +)))

(deftest parse-op-test
  (are [token expected] (= expected (parse-op token))
    "9"     {:op :insert, :n 9}
    "12"    {:op :insert, :n 12}
    "*34"   {:op :mul, :n 34}
    "/5"    {:op :div, :n 5}
    "10->2" {:op :replace, :a "10", :b "2"}
    "oct"   {:op :oct}
    "bksp"  {:op :bksp}))

(deftest parse-test
  (is (= [{:op :insert, :n 9} {:op :mul, :n 9} {:op :oct}]
         (parse "[9] [*9] [oct]\n"))))

(deftest apply-op-test
  (are [state token expected] (= expected (apply-op state (parse-op token)))
    0   "5"    5
    1   "5"    15
    2   "*5"   10
    25  "/5"   5
    26  "/5"   5
    121 "2->3" 131
    100 "oct"  144
    8   "oct"  10
    12  "bksp" 1
    1   "bksp" 0))

(deftest execute-test
  (is (= 999 (execute (parse "[9] [9] [9]"))))
  (is (= 121 (execute (parse "[9] [*9] [oct]")))))

(deftest solve1-test
  (is (= 4268 (solve1 "[9] [*9] [/2] [1->9] [oct] [bksp]"))))

(comment
  (def ex1 "[9] [*9] [/2] [1->9] [oct] [bksp]")
  (parse ex1)
  (apply-op 0 (parse-op "5"))                    ;=> 5
  (apply-op 1 (parse-op "5"))                    ;=> 15
  (apply-op 2 (parse-op "*5"))                   ;=> 10
  (apply-op 25 (parse-op "/5"))                  ;=> 5
  (apply-op 26 (parse-op "/5"))                  ;=> 5
  (apply-op 121 (parse-op "2->3"))               ;=> 131
  (apply-op 100 (parse-op "oct"))                ;=> 144
  (apply-op 8 (parse-op "oct"))                  ;=> 10
  (apply-op 12 (parse-op "bksp"))                ;=> 1
  (apply-op 1 (parse-op "bksp"))                 ;=> 0
  (solve1 ex1) ;=> 4268
  (solve1 (slurp "5.input")) ;=> 17847
  (solve2 ex1) ;=> 35332647
  (solve2 (slurp "5.input"))) ;=> 44938430
