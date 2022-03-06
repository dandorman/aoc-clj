(ns aoc.y2020.utils)

(defn map-vals [f m]
  (persistent!
    (reduce-kv (fn [m' k v]
                 (assoc! m' k (f v)))
               (transient {})
               m)))

(defn index-by [f l]
  (persistent!
    (reduce (fn [m x]
              (assoc! m (f x) x))
            (transient {})
            l)))