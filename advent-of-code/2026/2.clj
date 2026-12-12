(require '[clojure.string :as str])

;; the number of steps to get from
;; the key to the next waypoint
(def steps
  ;;     r  o  y  g  b  v <-- next waypoint
  {\r [6, 1, 2, 3, 4, 5],
   \o [5, 6, 1, 2, 3, 4],
   \y [4, 5, 6, 1, 2, 3],
   \g [3, 4, 5, 6, 1, 2],
   \b [2, 3, 4, 5, 6, 1],
   \v [1, 2, 3, 4, 5, 6]})
(def wayindex {\r 0, \o 1, \y 2, \g 3, \b 4, \v 5})

;; TODO: is there a modulus math thing here?

(defn total_distance [program]
  (let [program2 (cons \r program) ; starting state is \r so prepend
        pairs (partition 2 1 program2)
        total (reduce
               (fn [acc [cur nxt]]
                 (let [nxt_ix (get wayindex nxt)
                       steps_to (get steps cur)
                       dist (get steps_to nxt_ix)]
                   (+ acc dist)))
               0 ; total distance
               pairs)]
    total))

(def color->priority
  {\r 6, \v 5, \b 4, \g 3, \y 2, \o 1})
(defn maximize_distance [program]
  (let [priority (partial get color->priority)
        optimized_program (apply str (sort-by priority > program))
        distance (total_distance optimized_program)]
    [optimized_program, distance]))

(def program (str/trim (slurp "d2.input")))
(println (total_distance program))
(println (maximize_distance program))

;;;
;;; solution: sort by prio descending
;;;
;;; guarantee: robot always starts from r 
;;;  
;;;   r o y g b v
;;;r *6*1 2 3 4*5*<-- steps from r to ?
;;;o *5*6*1 2 3 4 <-- steps from o to ?
;;;y  4*5*6*1 2 3 <-- steps from y to ?
;;;g  3 4*5*6*1 2 <-- steps from g to ?
;;;b  2 3 4*5*6*1 <-- steps from b to ?
;;;v  1 2 3 4*5*6*<-- steps from v to ?
;;;
;;;   6 1 2 3 4 5 <-- priority (pick the highest prio left)
;;;   r o y g b v
;;;
;;; we are always guaranteed that in rvbgyo, we only have letters on the right left
;;; the letters only ever flow this direction and some could just be omitted
;;; r -> v -> o -> y -> g -> b
;;; r ------> o ------> g -> b (example of missing letters)
;;; 6    5    4    3    2    1
;;;
;;; this is why a total order can be defined statically
;;;
;;; r o y g b v
;;; 6 1 2 3 4 5 <-- steps from r to ?
;;;
;;; r v b g y o
;;; 0 1 2 3 4 5
;;;
;;; vrvbvg
;;; 101213
;;; 011123
;;; rvvvbg
