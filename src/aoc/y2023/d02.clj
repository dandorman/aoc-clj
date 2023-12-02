(ns aoc.y2023.d02
  (:require
    [clojure.string :as str]))

;;
;; input parsing
;;

(defn parse-color [color-str]
  (let [[_ num color] (re-matches #"(\d+) (red|green|blue)" color-str)
        num (Long/parseLong num)
        color (keyword color)]
    [color num]))

(defn parse-cube-set [cube-set-str]
  (let [colors (str/split cube-set-str #", ")]
    (into {} (map parse-color) colors)))

(defn parse-cube-sets [cube-sets-str]
  (let [games (str/split cube-sets-str #"; ")]
    (mapv parse-cube-set games)))

(defn parse-game [line]
  (let [[_ id games] (re-matches #"^Game (\d+): (.+)$" line)
        id (Long/parseLong id)
        games (parse-cube-sets games)]
    [id games]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (into {} (map parse-game))))

;;
;; part one
;;

(defn possible? [available game]
  (and (<= (:red game 0) (:red available 0))
       (<= (:green game 0) (:green available 0))
       (<= (:blue game 0) (:blue available 0))))

(defn part-1 [input]
  (let [id->game (parse-input input)
        available {:red 12 :green 13 :blue 14}]
    (transduce
      (keep (fn [[id games]] (when (every? (partial possible? available) games) id)))
      +
      id->game)))

;;
;; part two
;;

(def required-cubes (partial apply merge-with max))

(def power (comp (partial reduce *) vals required-cubes))

(defn part-2 [input]
  (let [games (vals (parse-input input))]
    (transduce (map power) + games)))
