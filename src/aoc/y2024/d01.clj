(ns aoc.y2024.d01
  (:require
    [clojure.edn :as edn]))

(defn parse-input [input]
  (->> (str \[ input \])
       edn/read-string
       (partition-all 2)
       (reduce (fn [acc [a b]]
                 (-> acc
                     (update 0 conj a)
                     (update 1 conj b)))
               [[] []])))

(defn part-1 [input]
  (->> input
       parse-input
       (mapv sort)
       (apply map (fn [a b] (abs (- a b))))
       (reduce +)))

(defn part-2 [input]
  (let [[numbers freqs] (parse-input input)
        freqs (frequencies freqs)]
    (transduce (map #(* % (get freqs % 0)))
               +
               numbers)))
