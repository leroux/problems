(ns util)

;; debug helper: prints a label and a value, then returns the value unchanged,
;; so you can drop it into a ->> pipeline: (->> x (f) (spy "after f") (g))
(defn spy
  ([x] (spy "spy" x))
  ([label x]
   (println label "=>" (pr-str x))
   x))

;; the same for -> pipelines, which pass the value as the first argument
(defn spy-> [x label]
  (spy label x))
