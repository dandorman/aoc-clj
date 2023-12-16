(ns aoc.y2023.d12
  (:require
    [clojure.edn :as edn]
    [clojure.string :as str]))


(defn parse-line [line]
  (let [[row groups] (str/split line #"\s+")
        row (vec row)
        groups (edn/read-string (format "[%s]" groups))]
    [row groups]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv parse-line)))

(defn next-paths [in [path groups in-group? :as x]]
  ;(println :next-paths in x)
  (let [[curr & _] in]
    (case curr
      \. (cond
           (and in-group? ((fnil pos? -1) (first groups)))
           []

           ((fnil zero? 0) (first groups))
           [[(conj path \.) (cond-> groups (seq groups) (subvec 1)) false]]

           :else
           [[(conj path \.) groups false]])

      \# (if ((fnil zero? 0) (first groups))
           []
           [[(conj path \#) (update groups 0 dec) true]])

      \? (into [] (concat (next-paths (assoc in 0 \.) x)
                          (next-paths (assoc in 0 \#) x)))

      nil
      (if (and (< (count groups) 2) ((fnil zero? 0) (first groups)))
        [x]
        []))))

(defn process-row [in groups]
  (loop [in in
         paths [[[] groups false]]]
    #_(println :process-row in (count paths))
    (let [paths' (into [] (mapcat (partial next-paths in) paths))]
      (if (seq in)
        (recur (subvec in 1) paths')
        paths'))))

(defn part-1 [input]
  (let [rows+groups (parse-input input)]
    (transduce
      (comp (map (partial apply process-row))
            (map count))
      +
      0
      rows+groups)))

(defn unfold [row groups]
  (let [row' (into [] (apply concat (interpose [\?] (repeat 5 row))))
        groups' (into [] (apply concat (repeat 5 groups)))]
    [row' groups']))

(defn part-2 [input]
  (let [rows+groups (parse-input input)
        rows+groups (mapv (partial apply unfold) rows+groups)]
    (transduce
      (comp (map (partial apply process-row))
            (map count))
      +
      0
      rows+groups)))

(comment
  (require 'hashp.core)
  (require '[aoc.util :as u])
  (let [in (u/input 2023 12 "example")]
    (part-1 in)))
