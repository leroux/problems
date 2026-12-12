(ns day3
  (:require [clojure.string :as str]
            [clojure.math.combinatorics :as combo]))

;; "#.#\n..." -> [[0 2] ...]: one vector per row, holding the x of each tree
(defn parse-trees [s]
  (mapv (fn [line]
          (into [] (keep-indexed (fn [x ch] (when (= ch \#) x))) line))
        (str/split-lines s)))

;; every tree as an [x y] point
(defn tree-points [rows]
  (set (for [[y xs] (map-indexed vector rows)
             x      xs]
         [x y])))

;; every two trees in the same row: possible top edges of a square
(defn row-pairs [rows]
  (for [[y xs] (map-indexed vector rows)
        [x1 x2] (combo/combinations xs 2)]
    [[x1 y] [x2 y]]))

;; the bottom corners a square with this top edge would need
(defn other-corners [[[x1 y] [x2 _]]]
  (let [side (- x2 x1)
        y2   (+ y side)]
    [[x1 y2] [x2 y2]]))

;; trees down-left of a, strictly left (skips a itself and trees directly below it,
;; which would re-count a grid-aligned square by its left edge)
(defn square-partners [rows [ax ay]]
  (for [y (range ay (count rows))
        x (take-while #(< % ax) (rows y))]
    [x y]))

;; edge a->p is one side of a square; returns the opposite side,
;; i.e. a and p each shifted by the edge turned 90° toward down-right
(defn opposite-edge [[[ax ay] [px py]]]
  (let [dx (- ax px)
        dy (- ay py)]
    [[(- ax dy) (+ ay dx)]
     [(- px dy) (+ py dx)]]))

(defn solve [s]
  (let [rows   (parse-trees s)
        trees  (tree-points rows)]
    (->> (row-pairs rows)
         (map other-corners)
         (filter #(every? trees %))
         count)))

(defn solve2 [s]
  (let [rows  (parse-trees s)
        trees (tree-points rows)]
    (count
     (for [a trees
           p (square-partners rows a)
           :when (every? trees (opposite-edge [a p]))]
       [a p]))))

(comment
  (def sample "##.\n##.\n...")

  (parse-trees sample)                           ;=> [[0 1] [0 1] []]
  (tree-points (parse-trees sample))             ;=> #{[0 0] [1 0] [0 1] [1 1]}
  (row-pairs (parse-trees sample))               ;=> ([[0 0] [1 0]] [[0 1] [1 1]])
  (other-corners [[0 0] [1 0]])                  ;=> [[0 1] [1 1]]
  (square-partners (parse-trees sample) [1 0])   ;=> ([0 0] [0 1])
  (square-partners (parse-trees sample) [0 1])   ;=> ()

  (solve sample)                                 ;=> 1
  (solve "#.#\n...\n#.#")                        ;=> 1
  (solve "##.\n#..")                             ;=> 0
  (solve "###\n###")                             ;=> 2
  (solve (slurp "3.input"))

  (solve2 sample)                                ;=> 1
  (solve2 (slurp "3.input")))                    ;=> 1353
