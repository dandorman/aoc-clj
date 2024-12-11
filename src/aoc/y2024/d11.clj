(ns aoc.y2024.d11
  (:require
    [clojure.edn :as edn]))

(defn parse-input [input]
  (map str (edn/read-string (str \[ input \]))))

(defn blink* [stone]
  (cond
    (= stone "0")
    ["1"]

    (even? (count stone))
    (let [mid (/ (count stone) 2)
          left (subs stone 0 mid)
          right (-> stone
                    (subs mid)
                    ^[String] Long/parseLong
                    str)]
      [left right])

    :else
    [(str (* 2024 (Long/parseLong ^String stone)))]))

(defn blink [stones]
  (->> stones
       (reduce (fn [stones' stone]
                 (reduce conj! stones' (blink* stone)))
               (transient []))
       persistent!))

(defn part-1 [input]
  (let [stones (parse-input input)]
    (->> stones
         (iterate blink)
         (drop 25)
         first
         count)))

(declare count-stones-memo)

(defn count-stones [target-depth current-depth stone]
  (if (= target-depth current-depth)
    1
    (let [stones (blink* stone)]
      (transduce (map (partial count-stones-memo target-depth (inc current-depth))) + 0 stones))))

(def count-stones-memo (memoize count-stones))

(defn part-2 [input target-depth]
  (let [stones (parse-input input)]
    (transduce (map (partial count-stones-memo target-depth 0)) + 0 stones)))
