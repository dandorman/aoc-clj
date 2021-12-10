(ns aoc.y2021.d10
  (:require [clojure.string :as str]))

(defn check-line [line]
  (loop [[head & tail] (seq line)
         stack []]
    (when head
      (cond
        (#{\( \[ \{ \<} head)
        (recur tail (conj stack head))

        (#{\) \] \} \>} head)
        (if (= (peek stack) (get {\) \( \] \[ \} \{ \> \<} head))
          (recur tail (pop stack))
          head)

        :else
        (throw (ex-info "invalid character" {:char head}))))))

(def score {\) 3 \] 57 \} 1197 \> 25137})

(defn part-1 [input]
  (let [lines (str/split-lines input)]
    (transduce
      (comp
        (keep check-line)
        (map score))
      +
      lines)))

(defn complete-line [line]
  (loop [[head & tail] (seq line)
         stack []]
    (if head
      (cond
        (#{\( \[ \{ \<} head)
        (recur tail (conj stack head))

        (#{\) \] \} \>} head)
        (if (= (peek stack) (get {\) \( \] \[ \} \{ \> \<} head))
          (recur tail (pop stack))
          nil)

        :else
        (throw (ex-info "invalid character" {:char head})))
      (reverse stack))))

(defn score-stack [stack]
  (reduce (fn [score ch]
            (+ (* score 5) (get {\( 1 \[ 2 \{ 3 \< 4} ch)))
          0
          stack))

(defn part-2 [input]
  (let [lines (str/split-lines input)
        scores (->> lines
                    (keep complete-line)
                    (map score-stack)
                    sort)]
    (nth scores (quot (count scores) 2))))
