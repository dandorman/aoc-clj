(ns aoc.y2024.d20-test
  (:require [aoc.util :as u]
            [aoc.y2024.d20 :refer [gather-shortcuts parse-input part-1 part-2 solve-maze time-saved]]
            [clojure.test :refer [deftest is]]))

(def example-input (u/input 2024 20 "example"))

(def input (u/input 2024 20))

(deftest part-1-test
  (is (= {2 14
          4 14
          6 2
          8 4
          10 2
          12 3
          20 1
          36 1
          38 1
          40 1
          64 1}
         (-> example-input parse-input solve-maze time-saved frequencies)))
  (is (= 1448 (part-1 input))))

(deftest part-2-test
  (is (= {50 32
          52 31
          54 29
          56 39
          58 25
          60 23
          62 20
          64 19
          66 12
          68 14
          70 12
          72 22
          74 4
          76 3}
         (-> example-input
             parse-input
             gather-shortcuts
             :time-saved
             (->> (filter #(<= 50 %))
                  frequencies)))))

(deftest ^:slow part-2-test-frd
  (is (= 1017615 (part-2 input))))
