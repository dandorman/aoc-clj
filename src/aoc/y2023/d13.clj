(ns aoc.y2023.d13
  (:require
    [aoc.util :as u]))

(defn parse-input [input]
  (->> input
       u/contiguous-lines
       (mapv (partial mapv vec))))

(defn reflection-indexes [pattern]
  (->> pattern
       (partition 2 1)
       (map-indexed (fn [i x] [i x]))
       (keep (fn [[i [a b]]] (when (= a b) i)))))

(defn reflection-iterator [pattern idx]
  (->> [idx (inc idx)]
       (iterate (fn [i] (-> i (update 0 dec) (update 1 inc))))
       (take-while (fn [[s e]] (and (<= 0 s) (< e (count pattern)))))
       reverse))

(defn reflection? [pattern index]
  (every? (fn [[a b]] (= (nth pattern a) (nth pattern b)))
          (reflection-iterator pattern index)))

(defn reflection
  ([pattern]
   (reflection pattern nil))
  ([pattern original]
   (->> pattern
        reflection-indexes
        (remove (partial = original))
        (some (fn [idx] (when (reflection? pattern idx) idx))))))

(defn lines-before-reflection [pattern]
  (if-let [idx (reflection pattern)]
    (inc idx)
    0))

(defn summarize [pattern]
  (+ (* 100 (lines-before-reflection pattern))
     (lines-before-reflection (u/transpose pattern))))

(defn part-1 [input]
  (->> input
       parse-input
       (transduce (map summarize) +)))

(defn reflection-line-iterator [pattern idx]
  (->> (reflection-iterator pattern idx)
       (map (fn [[a b]]
              [[a (nth pattern a)] [b (nth pattern b)]]))))

(defn diff-indexes [a b]
  (filter #(not= (nth a %) (nth b %))
          (range (count a))))

(defn smudge [pattern idx]
  (reduce (fn [fixed? [[a-idx a] [b-idx b]]]
            (let [[diff-idx & others] (diff-indexes a b)]
              (cond
                (and (nil? diff-idx) (empty? others))
                fixed?

                (or fixed? (seq others))
                (reduced nil)

                :else
                [[a-idx diff-idx] [b-idx diff-idx]])))
          nil
          (reflection-line-iterator pattern idx)))

(defn smudges [pattern]
  (mapcat identity (keep (partial smudge pattern) (range (count pattern)))))

(defn desmudge [pattern at]
  (update-in pattern at {\. \# \# \.}))

(defn desmudged-summaries [original-reflection pattern]
  (->> pattern
       smudges
       (map (partial desmudge pattern))
       (keep #(reflection % original-reflection))))

(defn smudged-summary [pattern]
  (let [h-original (reflection pattern)
        h-desmudged (->> pattern
                         (desmudged-summaries h-original)
                         (map #(-> % inc (* 100))))
        pattern' (u/transpose pattern)
        v-original (reflection pattern')
        v-desmudged (->> pattern'
                         (desmudged-summaries v-original)
                         (map inc))]
    (some identity (concat h-desmudged v-desmudged))))

(defn part-2 [input]
  (->> input
       parse-input
       (transduce (map smudged-summary) +)))
