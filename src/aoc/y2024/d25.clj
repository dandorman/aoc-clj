(ns aoc.y2024.d25
  (:require
    [aoc.util :as u]))

(defn parse-lock [lines]
  (->> lines
       (drop 1)
       u/transpose
       (mapv (fn [line]
               (->> line
                    (take-while #(= % \#))
                    count)))))

(defn parse-input [input]
  (let [{locks true keys false} (->> input
                                     u/contiguous-lines
                                     (group-by #(= "#####" (first %))))
        locks (map parse-lock locks)
        keys (map (comp parse-lock reverse) keys)]
    {:locks locks :keys keys}))

(defn key-fits? [key lock]
  (->> (map + lock key)
       (every? #(<= % 5))))

(defn part-1 [input]
  (let [{:keys [locks keys]} (parse-input input)]
    (count
      (for [key keys
            lock locks
            :when (key-fits? key lock)]
        :ok))))

(defn part-2 [input])

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2024 25 #_"example")]
    (part-1 in)
    #_(parse-input in)))
