(require '[clojure.string :as str])

(defn soln [fname]
  (let [content (slurp fname)
        lines (str/split-lines content)
        nums (map parse-long lines)
        counts (reduce
                (fn [acc item] (update acc item (fnil inc 0)))
                {}
                nums)
        sorted (sort-by val > counts)
        top3 (into [] (take 3 (keys sorted)))
        bottom3 (into [] (take-last 3 (keys sorted)))]
    [top3 (apply * top3) bottom3 (apply * bottom3)]))

(println (soln "d1p1.input"))
