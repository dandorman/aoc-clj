(ns aoc.y2023.d03
  (:require
    [clojure.string :as str]))

(defn parse-input [input]
  (->> input
       str/split-lines
       (mapv vec)))

;;
;; utilities
;;

(def numbers #{\0 \1 \2 \3 \4 \5 \6 \7 \8 \9})

;;
;; part 1
;;

(def ignore (conj numbers \. nil))

(defn symbol-neighbors [schematic row col]
  (for [dr (range -1 2)
        dc (range -1 2)
        :when (not (and (zero? dr) (zero? dc)))
        :let [r (+ row dr)
              c (+ col dc)
              nbr (get-in schematic [r c])]
        :when (not (contains? ignore nbr))]
    nbr))

(defn find-part-numbers [schematic]
  (loop [row 0
         col 0
         digits (StringBuilder.)
         part-number? false
         part-numbers []]
    (cond
      (<= (count schematic) row)
      part-numbers

      (<= (count (nth schematic row)) col)
      (if part-number?
        (let [part-number (Long/parseLong (str digits))]
          (recur (inc row) 0 (doto digits (.setLength 0)) false (conj part-numbers part-number)))
        (recur (inc row) 0 digits part-number? part-numbers))

      :else
      (let [ch (get-in schematic [row col])]
        (if (contains? numbers ch)
          (let [digits (.append digits ch)
                part-number? (or part-number?
                                 (let [nbrs (symbol-neighbors schematic row col)]
                                   (not (empty? nbrs))))]
            (recur row (inc col) digits part-number? part-numbers))
          (if (empty? digits)
            (recur row (inc col) digits false part-numbers)
            (if part-number?
              (let [part-number (Long/parseLong (str digits))
                    part-numbers (conj part-numbers part-number)]
                (recur row (inc col) (doto digits (.setLength 0)) false part-numbers))
              (recur row (inc col) (doto digits (.setLength 0)) false part-numbers))))))))

(defn part-1 [input]
  (let [schematic (parse-input input)
        part-numbers (find-part-numbers schematic)]
    (reduce + part-numbers)))

;;
;; part 2
;;

(defn gear-neighbors [schematic row col]
  (loop [r (dec row)
         c (dec col)
         state :start-row
         digits (StringBuilder.)
         cogs []]
    (cond
      (< (inc row) r)
      cogs

      (< r 0)
      (recur (inc r) c state digits cogs)

      (< c 0)
      (case state
        :start-row
        (recur r (inc c) :scanning-forward digits cogs)

        :scanning-back
        (recur r (inc c) :collecting digits cogs)

        (recur r (inc c) state digits cogs))

      (and (= r row) (= c col))
      (if (= state :collecting)
        (recur r (inc c) :scanning-forward (StringBuilder.) (conj cogs (Long/parseLong (str digits))))
        (recur r (inc c) state digits cogs))

      (< (count (nth schematic r)) c)
      (case state
        :collecting
        (recur (inc r) (dec col) :start-row (StringBuilder.) (conj cogs (Long/parseLong (str digits))))

        (recur (inc r) (dec col) :start-row digits cogs))

      (< (inc col) c)
      (if (= state :collecting)
        (let [ch (get-in schematic [r c])]
          (if (contains? numbers ch)
            (recur r (inc c) state (.append digits ch) cogs)
            (recur (inc r) (dec col) :start-row (StringBuilder.) (conj cogs (Long/parseLong (str digits))))))
        (recur (inc r) (dec col) :start-row digits cogs))

      :else
      (let [ch (get-in schematic [r c])]
        (if (contains? numbers ch)
          (case state
            :start-row
            (recur r (dec c) :scanning-back digits cogs)

            :scanning-back
            (recur r (dec c) state digits cogs)

            :scanning-forward
            (recur r (inc c) :collecting (.append digits ch) cogs)

            :collecting
            (recur r (inc c) state (.append digits ch) cogs)

            (recur r (inc c) :scanning-forward digits cogs))
          (case state
            :start-row
            (recur r (inc c) :scanning-forward digits cogs)

            :scanning-back
            (recur r (inc c) :collecting digits cogs)

            :scanning-forward
            (recur r (inc c) state digits cogs)

            :collecting
            (recur r (inc c) :scanning-forward (StringBuilder.) (conj cogs (Long/parseLong (str digits))))

            (assert false "can't get here")))))))

(defn find-gear-ratios [schematic]
  (loop [row 0
         col 0
         gear-ratios []]
    (cond
      (<= (count schematic) row)
      gear-ratios

      (<= (count (nth schematic row)) col)
      (recur (inc row) 0 gear-ratios)

      :else
      (let [c (get-in schematic [row col])]
        (if (= c \*)
          (let [nbrs (gear-neighbors schematic row col)]
            (if (= 2 (count nbrs))
              (recur row (inc col) (conj gear-ratios (apply * nbrs)))
              (recur row (inc col) gear-ratios)))
          (recur row (inc col) gear-ratios))))))

(defn part-2 [input]
  (let [schematic (parse-input input)
        gear-ratios (find-gear-ratios schematic)]
    (reduce + gear-ratios)))

(comment
  (require '[hashp.core])
  (require '[aoc.util :as u])
  (let [in (u/input 2023 3 "example")]
    (part-2 in)))
