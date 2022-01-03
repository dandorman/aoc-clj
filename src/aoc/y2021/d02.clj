(ns aoc.y2021.d02
  (:require [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (map #(let [[dir dist] (str/split % #"\s+")]
               [(keyword dir) (Long/parseLong dist)]))))

(defn move-with [move-fn commands]
  (let [{:keys [depth horizontal]} (reduce move-fn
                                           {:aim 0
                                            :depth 0
                                            :horizontal 0}
                                           commands)]
    (* depth horizontal)))

(defn move [pos [dir dist]]
  (case dir
    :forward (update pos :horizontal + dist)
    :down (update pos :depth + dist)
    :up (update pos :depth - dist)))

(def part-1 (comp (partial move-with move) parse-input))

(defn aimed-move [pos [dir dist]]
  (case dir
    :forward (-> pos
                 (update :horizontal + dist)
                 (update :depth + (* (:aim pos) dist)))
    :down (update pos :aim + dist)
    :up (update pos :aim - dist)))

(def part-2 (comp (partial move-with aimed-move) parse-input))
