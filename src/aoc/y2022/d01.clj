(ns aoc.y2022.d01
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]
    [net.cgrand.xforms.rfs :as rfs]))

(defn parse-input [input]
  (into []
        (comp
          (partition-by empty?)
          (map (partial map edn/read-string))
          (map (partial keep identity))
          (keep seq))
        (str/split-lines input)))

(defn top [n coll]
  (loop [top-n (sorted-set)
         [item & rst] coll]
    (if item
      (recur
        (if (< (count top-n) n)
          (conj top-n item)
          (let [smallest (first top-n)]
            (if (< smallest item)
              (-> top-n (disj smallest) (conj item))
              top-n)))
        rst)
      top-n)))

(defn part-1 [input]
  (->> input
       parse-input
       (transduce (map (partial reduce +)) rfs/max)))

(defn part-2 [input]
  (let [elf-calories (parse-input input)
        totals (map (partial reduce +) elf-calories)]
    (->> totals
         (top 3)
         (reduce +))))
