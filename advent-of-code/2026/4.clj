(ns day4
  (:require [clojure.string :as str]))

;; smallest window size whose mod buckets each need at most one letter;
;; the window as long as the string always passes, so this never returns nil
(defn min_instruction_count [s]
  (first
   (for [window-size (range 1 (inc (count s)))
         :when (->> s
                    ; get the index % window-size which we call a mod bucket
                    ; "roygbv" 2
                    ; => [[0 r] [1 o] [0 y] [1 g] [0 b] [1 v]]
                    (map-indexed (fn [idx itm] [(mod idx window-size) itm]))
                    ; group by mod bucket
                    ; => {0 [[0 r] [0 y] [0 b]], 1 [[1 o] [1 g] [1 v]]}
                    (group-by first)
                    vals
                    ; keep only the letters in each bucket, without ?, as a set
                    ; => (#{r y b} #{o g v})
                    (map #(->> % (map second) (remove #{\?}) set))
                    ; the window works if no bucket needs two different letters
                    (every? #(<= (count %) 1)))]
     window-size)))

;; sum the smallest window size of each line
(defn solve [s]
  (->> (str/split-lines s)
       (map min_instruction_count)
       (reduce +)))

;; sum the smallest window size of each line
(defn solve2 [s]
  (min_instruction_count (str/replace s "\n" "")))

(comment
  (min_instruction_count "rgbrgbrgbr")           ;=> 3
  (min_instruction_count "o??v???y")             ;=> 5
  (min_instruction_count "??bg?v??")             ;=> 4
  (min_instruction_count "??b?????")             ;=> 1
  (min_instruction_count "???")                  ;=> 1
  (min_instruction_count "goyr")                 ;=> 4

  (solve (slurp "4.input"))                     ;=> 8076
  (solve2 (slurp "4.input")))                  ;=> 8076
