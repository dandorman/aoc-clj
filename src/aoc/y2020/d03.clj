(ns aoc.y2020.d03)

(defn count-trees
  ([lines slope]
   (count-trees lines slope 0))
  ([lines [right down :as slope] trees]
   (if (empty? lines)
     trees
     (let [lines (->> lines
                      (map (partial drop right))
                      (drop down))
           tree? (= \# (ffirst lines))]
       (recur lines slope (cond-> trees tree? inc))))))

(defn solve [lines slopes]
  (let [lines (map cycle lines)]
    (pmap (partial count-trees lines) slopes)))

(defn part-1 [lines]
  (first (solve lines [[3 1]])))

(defn part-2 [lines]
  (let [slopes [[1 1] [3 1] [5 1] [7 1] [1 2]]]
    (reduce * (solve lines slopes))))
